package mobi.audax.base.bo.impl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.mindrot.jbcrypt.BCrypt;
import org.simplejavamail.email.EmailBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import mobi.audax.base.api.storage.StorageUtils;
import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.bo.ICartaoBo;
import mobi.audax.base.bo.IDocumentoBo;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.bo.IPessoaBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IPassageriroDao;
import mobi.audax.base.dto.ConfirmPaymentPixDTO;
import mobi.audax.base.dto.passageiro.PassageiroUpdate;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.exception.SenhaException;
import mobi.audax.base.util.Constants;
import mobi.audax.base.util.MailService;
import mobi.audax.base.util.Util;

@Service
public class PassageiroBo extends AbstractService<Passageiro> implements IPassageiroBo {

    @Autowired
    private IPassageriroDao dao;
    @Autowired
    private ICartaoBo iCartaoBo;
    @Autowired
    private IDocumentoBo iDocumentoBo;
    @Autowired
    private IPessoaBo iPessoaBo;

    @Override
    protected IOperations<Passageiro> getDao() {

        return dao;
    }

    private String jwtToken(Passageiro entity) {
        return Jwts.builder()
                .setSubject(entity.getEmail())
                .setIssuer(entity.getClass().getSimpleName())
                .setAudience(entity.getPessoa().getNome())
                .setId(String.valueOf(entity.getId()))
                .setIssuedAt(new Date())
                .setExpiration(Date.from(LocalDateTime.now().plusMinutes(30L).atZone(ZoneId.systemDefault()).toInstant()))
                .signWith(Constants.CHAVE)
                .compact();
    }

    private Passageiro loginDefaults(Passageiro passageiro, String token) {
        passageiro.setUltimoAcesso(Calendar.getInstance().getTime());
        passageiro.setHash(DigestUtils.md5Hex(String.valueOf(Calendar.getInstance().getTimeInMillis())));
        passageiro.setPushId(token);
        passageiro = dao.persist(passageiro);
        passageiro.setToken(this.jwtToken(passageiro));
        return passageiro;
    }

    @Override
    public Passageiro login(String email, String senha, String pushToken) throws LoginException, SenhaException {
        var passageiro = dao.byEmail(email);
        if (passageiro == null) {
            throw new LoginException();
        }
        if ((StringUtils.isBlank(passageiro.getSenha())) || !BCrypt.checkpw(senha, passageiro.getSenha())) {
            throw new SenhaException();
        }
        return this.loginDefaults(passageiro, pushToken);
    }

    @Override
    public Passageiro loginGoogle(String fireBaseId, String pushToken) throws LoginException {
        var passageiro = dao.byFireBaseId(fireBaseId);
        if (passageiro == null) {
            throw new LoginException();
        }
        return this.loginDefaults(passageiro, pushToken);
    }

    @Override
    public Passageiro persistOrThrow(Passageiro passageiro) throws Exception {
        var keepOldPwd = false;
        if (passageiro == null) {
            throw new EntityNotFoundException(Passageiro.class.getSimpleName());
        }
        // boolean matched = BCrypt.checkpw(entity.getSenha(), passageiro.getSenha());
        if (passageiro.getId() != null) {
            var entity = dao.load(passageiro.getId());
            if (StringUtils.isBlank(passageiro.getSenha())) {
                passageiro.setSenha(entity.getSenha());
                keepOldPwd = true;
            }
        } else {
            if (dao.byEmail(passageiro.getEmail()) != null) {
                throw new DuplicateConstraintViolationException("O login/e-mail informado já está associado RotaPassageiroRestful outro passageiro.");
            }
        }
        if (!keepOldPwd) {
            passageiro.setSenha(BCrypt.hashpw(passageiro.getSenha(), BCrypt.gensalt()));
        }
        return super.persist(passageiro);
    }

    @Override
    public Passageiro byEmail(String email) {
        return dao.byEmail(email);
    }

    @Override
    public Passageiro byHash(String hash) {
        return dao.byHash(hash);
    }

    @Override
    public Passageiro refreshJwt(String hash) throws LoginExpiradoException {
        var entity = dao.byHash(hash);
        if (entity != null) {
            entity.setToken(this.jwtToken(entity));
            return entity;
        } else {
            throw new LoginExpiradoException();
        }
    }

    @Override
    public String genereHash() {
        return DigestUtils.md5Hex(String.valueOf(Calendar.getInstance().getTimeInMillis()));
    }

    @Override
    public List<CoordenadaDto> viagensFrequentes(Long id_passageiro) {
        return dao.viagensFrequentes(id_passageiro);
    }

    @Transactional(rollbackOn = {Exception.class})
    @Override
    public Passageiro create(Passageiro passageiro) throws DuplicateConstraintViolationException {
        var has = this.byEmail(passageiro.getEmail());
        if (has != null) {
            throw new DuplicateConstraintViolationException("E-mail");
        }
        var base64 = passageiro.getPessoa().getFotoPerfil().getCaminho();
        if (Util.isBase64(base64)) {
            var su = new StorageUtils();
            var path = su.storage(base64, ".jpg");
            passageiro.getPessoa().getFotoPerfil().setCaminho(path);
        }
        passageiro.getPessoa().getFotoPerfil().setNome("fotoperfil"); // por conta do google que já vem a URL
        if (StringUtils.isNotBlank(passageiro.getSenha())) {
            passageiro.setSenha(BCrypt.hashpw(passageiro.getSenha(), BCrypt.gensalt()));
        }

        //<editor-fold defaultstate="collapsed" desc="persist arquivo e pessoa (nessa ordem)">
        var pessoa = passageiro.getPessoa();
        var arquivo = pessoa.getFotoPerfil();
        if (arquivo != null) {
            arquivo = this.iDocumentoBo.persist(arquivo);
            pessoa.setFotoPerfil(arquivo);  // sobrecarga
        }
        pessoa = this.iPessoaBo.persist(pessoa);
        passageiro.setPessoa(pessoa);  // sobrecarga
        //</editor-fold>

        var entity = super.persist(passageiro);
        //<editor-fold defaultstate="collapsed" desc="salvar o cartão de crédito do passageiro">
//        var cartao = passageiro.getCartao();
//        cartao.setPassageiro(entity);
//        this.iCartaoBo.persist(cartao);
        //</editor-fold>

        return entity;
    }

    @Transactional(rollbackOn = {Exception.class})
    @Override
    public Passageiro update(PassageiroUpdate passageiro) throws EntityNotFoundException {
        var entity = this.load(passageiro.getId());
        if (entity != null) {
            if (StringUtils.isNotBlank(passageiro.getFoto())) {
                var base64 = passageiro.getFoto();
                if (Util.isBase64(base64)) {
                    var su = new StorageUtils();
                    var path = su.storage(base64, ".jpg");
                    entity.getPessoa().getFotoPerfil().setCaminho(path);
                }
            }
            entity.getPessoa().setNome(passageiro.getNome());
            entity.setEmail(passageiro.getEmail());
            entity.getPessoa().setCelular(passageiro.getCelular());
            entity.setCidade(passageiro.getCidade());
            entity.getPessoa().setCep(passageiro.getCep());
            if (StringUtils.isNotBlank(passageiro.getSenha())) {
                entity.setSenha(BCrypt.hashpw(passageiro.getSenha(), BCrypt.gensalt()));
            }
            this.iDocumentoBo.persist(entity.getPessoa().getFotoPerfil());
            this.iPessoaBo.persist(entity.getPessoa());
            return this.persist(entity);
        } else {
            throw new EntityNotFoundException("Passageiro");
        }
    }

    @Override
    public void recuperarSenha(String b64) throws LoginException {
        var email = new String(Base64.getDecoder().decode(b64));
        var entity = this.dao.byEmail(email);
        if (entity == null) {
            throw new LoginException();
        }
        var token = this.jwtToken(entity);

        try {
            var ms = new MailService();
            var html = ms.recoveryHtmlData(token);
            var mail = EmailBuilder.startingBlank()
                    .from(Constants.APP_NAME, Constants.APP_EMAIL)
                    .to(entity.getEmail())
                    .withSubject(Constants.APP_NAME + " | Redefinição de senha")
                    .withPlainText(Util.stripTags(html))
                    .withHTMLText(html)
                    .buildEmail();

            ms.enviarEmail(mail);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void updatePassword(long id, String senha) {
        var entity = this.dao.load(id);
        entity.setSenha(BCrypt.hashpw(senha, BCrypt.gensalt()));
        this.dao.persist(entity);
    }
    
    @Override
    public ConfirmPaymentPixDTO findPushIdEndPassagemIdByEmail(String email) {
    	return dao.findPushIdEndPassagemIdByEmail(email);
    }

    public static void main(String[] args) {
		String hash = BCrypt.hashpw("admin", BCrypt.gensalt());
		System.out.println(hash);
	}

//    $2a$12$I98bVHBUPe/3cYUUoUCXEOOb0LlQIIkIkFAIGxZBAyzwBCRsL3FRy
    
}
