/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import io.jsonwebtoken.Jwts;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.transaction.Transactional;
import mobi.audax.base.api.storage.StorageUtils;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Usuario;
import mobi.audax.base.bo.IContaBancariaBo;
import mobi.audax.base.bo.IDocumentoBo;
import mobi.audax.base.bo.IEnderecoBo;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.bo.IPessoaBo;
import mobi.audax.base.bo.IRotaBo;
import mobi.audax.base.bo.IVeiculoBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IMotoristaDao;
import mobi.audax.base.dto.GanhosMotoristaMes;
import mobi.audax.base.dto.dashboard.DashBoardDto;
import mobi.audax.base.dto.motorista.HistoricoMotoristaDto;
import mobi.audax.base.dto.motorista.MotoristaLoginDto;
import mobi.audax.base.exception.AccessDeniedException;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.exception.SenhaException;
import mobi.audax.base.util.Constants;
import mobi.audax.base.util.Consulta;
import mobi.audax.base.util.MailService;
import mobi.audax.base.util.Util;
import org.simplejavamail.email.EmailBuilder;

/**
 *
 * @author links
 */
@Service
public class MotoristaBo extends AbstractService<Motorista> implements IMotoristaBo {

    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IMotoristaDao dao;
    @Autowired
    private IDocumentoBo iDocumentoBo;
    @Autowired
    private IEnderecoBo iEnderecoBo;
    @Autowired
    private IVeiculoBo iVeiculoBo;
    @Autowired
    private IPessoaBo iPessoaBo;
    @Autowired
    private IContaBancariaBo iContaBancariaBo;
    @Autowired
    private IRotaBo iRotaBo;

    @Override
    protected IOperations<Motorista> getDao() {
        return dao;
    }

    private String jwtToken(Motorista entity) {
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
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public MotoristaLoginDto login(String email, String senha, String pushId) throws LoginException, SenhaException, AccessDeniedException {
        var motorista = dao.byEmail(email);
        if (motorista == null) {
            throw new LoginException();
        }
        if (!BCrypt.checkpw(senha, motorista.getSenha())) {
            throw new SenhaException();
        }
        if (motorista.getDateAceito() == null) {
            throw new AccessDeniedException();
        }
        motorista.setPushId(pushId);
        motorista.setUltimoAcesso(Calendar.getInstance().getTime());
        motorista.setHash(DigestUtils.md5Hex(String.valueOf(Calendar.getInstance().getTimeInMillis())));
        var entity = super.persist(motorista);

        entity.setQtdViagens(viagemBo.viagensDoMotorista(motorista.getId()));
        entity.setDocumento(this.iDocumentoBo.loadByMotorista(motorista.getId()));
        entity.setToken(this.jwtToken(motorista));
        entity.setDiasTotais(this.diasNoSistema(entity));

        var dto = new MotoristaLoginDto();
        dto.setMotorista(entity);
        dto.setRotas(this.iRotaBo.gerarRotasDto(this.iRotaBo.listByMotorista(entity.getId())));

        return dto;
    }

    @Override
    public Motorista refreshJwt(String hash) throws LoginExpiradoException {
        var entity = dao.byHash(hash);
        if (entity != null) {
            entity.setToken(this.jwtToken(entity));
            entity.setDocumento(this.iDocumentoBo.loadByMotorista(entity.getId()));
            entity.setQtdViagens(viagemBo.viagensDoMotorista(entity.getId()));
            entity.setDiasTotais(this.diasNoSistema(entity));
            return entity;
        } else {
            throw new LoginExpiradoException();
        }
    }

    @Override
    public Motorista persistOrThrow(Motorista motorista) throws Exception {
        var keepOldPwd = false;
        if (motorista == null) {
            throw new EntityNotFoundException(Usuario.class.getSimpleName());
        }
        // boolean matched = BCrypt.checkpw(entity.getSenha(), motorista.getSenha());
        if (motorista.getId() != null) {
            var entity = dao.load(motorista.getId());
            if (StringUtils.isBlank(motorista.getSenha())) {
                motorista.setSenha(entity.getSenha());
                keepOldPwd = true;
            }
        } else {
            if (dao.byEmail(motorista.getEmail()) != null) {
                throw new DuplicateConstraintViolationException("O login/e-mail informado já está associado RotaPassageiroRestful outro motorista.");
            }
        }
        if (!keepOldPwd) {
            motorista.setSenha(BCrypt.hashpw(motorista.getSenha(), BCrypt.gensalt()));
        }
        return super.persist(motorista);
    }

    @Override
    public Motorista byEmail(String email) throws NullPointerException {
        if (email == null) {
            throw new NullPointerException();
        }
        return dao.byEmail(email);
    }

    @Override
    public Motorista byHash(String hash) {
        return dao.byHash(hash);
    }

    @Override
    public List<Motorista> listSolicitante(Consulta consulta) {
        return dao.listSolicitante(consulta);
    }

    @Override
    public List<Motorista> listAprovado(Consulta consulta) {
        return dao.listAprovado(consulta);
    }

    @Override
    public int quantidadeHistoricoViagem(Long id) {
        return dao.quantidadeHistoricoViagem(id);
    }

    private int diasNoSistema(Motorista motorista) {
        var input = new Date();
        var hoje = input.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        var aceito = motorista.getDateAceito().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return (int) Duration.between(aceito.atStartOfDay(), hoje.atStartOfDay()).toDays();
    }

    @Override
    public DashBoardDto carregarDash() {
        var dashBoardDto = new DashBoardDto();
        dashBoardDto.setMotoristasOnline(listOnlines());
        dashBoardDto.setQtdMotoristasCadastrados(listCadastrados().size());
        dashBoardDto.setQtdViagensFinalizadas(viagemBo.countFinalizadas());
        return dashBoardDto;
    }

    private List<Motorista> listOnlines() {
        return dao.listOnlines();
    }

    private List<Motorista> listCadastrados() {
        return dao.listCadastrados();
    }

    @Override
    public JSONArray listPaginacao(int limite, int paginacao, Long id) {
        List<HistoricoMotoristaDto> entitys = dao.listPaginacao(limite, paginacao, id);
        JSONArray jsArray = new JSONArray();
        entitys.forEach(entity -> {
            JSONObject obj = new JSONObject();
            obj.put("rota", entity.getRota());
            obj.put("paradas", entity.getParadas());
            obj.put("distancia", entity.getDistancia());
            obj.put("lucro", entity.getLucro());
            obj.put("data", entity.getData_viagem());
            obj.put("id_viagem", entity.getId_viagem());
            jsArray.put(obj);
        });
        return jsArray;
    }

    @Override
    public GanhosMotoristaMes ganhosMes(Long id_motorista) {
        return dao.ganhosMes(id_motorista);
    }

    @Transactional(rollbackOn = {Exception.class})
    @Override
    public Motorista create(Motorista motorista) throws DuplicateConstraintViolationException {
        var has = this.byEmail(motorista.getEmail());
        if (has != null) {
            throw new DuplicateConstraintViolationException("E-mail");
        }
        if (StringUtils.isNotBlank(motorista.getSenha())) {
            motorista.setSenha(BCrypt.hashpw(motorista.getSenha(), BCrypt.gensalt()));
        }

        var su = new StorageUtils();
        //<editor-fold defaultstate="collapsed" desc="salvando os documentos">
        var documentos = motorista.getDocumento();
        if (documentos != null) {
            for (var doc : documentos) {
                var base64 = doc.getCaminho();
                if (Util.isBase64(base64)) {
                    doc.setCaminho(su.storage(base64, ".jpg"));
                }
                doc.setAprovado(false);
            }
            motorista.setDocumento(this.iDocumentoBo.persist(documentos));
        }
        //</editor-fold>

        //<editor-fold defaultstate="collapsed" desc="salvando pessoa">
        //<editor-fold defaultstate="collapsed" desc="enviando s3">
        var base64 = motorista.getPessoa().getFotoPerfil().getCaminho();
        if (Util.isBase64(base64)) {
            var path = su.storage(base64, ".jpg");
            motorista.getPessoa().getFotoPerfil().setCaminho(path);
        }
        motorista.getPessoa().getFotoPerfil().setNome("fotoperfil");
        //</editor-fold>

        var pessoa = motorista.getPessoa();
        if (pessoa.getFotoPerfil() != null) {
            pessoa.setFotoPerfil(this.iDocumentoBo.persist(pessoa.getFotoPerfil()));  // sobrecarga
        }
        motorista.setPessoa(this.iPessoaBo.persist(pessoa));  // sobrecarga
        //</editor-fold>

        //<editor-fold defaultstate="collapsed" desc="salvando veículo">
        //<editor-fold defaultstate="collapsed" desc="enviando s3">
        base64 = motorista.getVeiculo().getFileFotoVeiculo().getCaminho();
        if (Util.isBase64(base64)) {
            var path = su.storage(base64, ".jpg");
            motorista.getVeiculo().getFileFotoVeiculo().setCaminho(path);
        }
        motorista.getVeiculo().getFileFotoVeiculo().setNome("veículo");
        //</editor-fold>

        var veiculo = motorista.getVeiculo();
        if (veiculo.getFileFotoVeiculo() != null) {
            veiculo.setFileFotoVeiculo(this.iDocumentoBo.persist(veiculo.getFileFotoVeiculo()));  // sobrecarga
        }
        motorista.setVeiculo(this.iVeiculoBo.persist(veiculo));  // sobrecarga
        //</editor-fold>

        if (Util.isBase64(motorista.getAntecedentesCriminais())) {
            var path = su.storage(motorista.getAntecedentesCriminais(), ".jpg");
            motorista.setAntecedentesCriminais(path);
        }

        motorista.setContaBancaria(this.iContaBancariaBo.persist(motorista.getContaBancaria()));
        motorista.setEndereco(this.iEnderecoBo.persist(motorista.getEndereco()));
        motorista.setDateCadastro(new Date());

        return super.persist(motorista);
    }

    @Override
    public void updatePassword(long id, String senha) {
        var entity = this.dao.load(id);
        entity.setSenha(BCrypt.hashpw(senha, BCrypt.gensalt()));
        this.dao.persist(entity);
    }

    @Override
    public List<Motorista> aprovados() {
        return dao.aprovados();
    }

}
