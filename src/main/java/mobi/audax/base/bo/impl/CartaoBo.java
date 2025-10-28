/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import mobi.audax.base.bean.Cartao;
import mobi.audax.base.bo.ICartaoBo;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.ICartaoDao;
import mobi.audax.base.dto.CartaoDto;
import mobi.audax.base.exception.AccessDeniedException;
import mobi.audax.base.exception.CriptoException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.util.EncryptorAesGcmPassword;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class CartaoBo extends AbstractService<Cartao> implements ICartaoBo {

    @Autowired
    private ICartaoDao dao;
    @Autowired
    private IPassageiroBo iPassageiroBo;
    @Autowired
    private EncryptorAesGcmPassword encryptorAesGcmPassword;

    @Override
    protected IOperations<Cartao> getDao() {
        return dao;
    }

    @Transactional(rollbackOn = {Exception.class})
    @Override
    public void updateOrThrow(Long id, String hash, Cartao cartao) throws EntityNotFoundException, LoginExpiradoException, AccessDeniedException, CriptoException {
        var older = this.load(id);
        if (older == null) {
            throw new EntityNotFoundException(Cartao.class.getSimpleName());
        }
        var passageiro = this.iPassageiroBo.byHash(hash);
        if (passageiro == null) {
            throw new LoginExpiradoException();
        }
        if (passageiro.getCartoes().stream().noneMatch(card -> card.getId().equals(older.getId()))) {
            throw new AccessDeniedException();
        }
        cartao.setPassageiro(older.getPassageiro());
        cartao.setId(id);
        try {
            cartao.setCreditCardNumber(encryptorAesGcmPassword.encrypt(cartao.getCreditCardNumber().getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new CriptoException();
        }
        super.persist(cartao);
    }

    @Override
    public List<Cartao> listAllByPassageiroHash(String hash) {
        var passageiro = this.iPassageiroBo.byHash(hash);
        if (passageiro != null) {
            return dao.listAllByPassageiroId(passageiro.getId());
        }
        return null;
    }

    @Override
    public String FindCreditCardTokenById(Long id) {
        return dao.findCreditCardTokenById(id);
    }

    @Override
    public Cartao validarNovoCartao(String hash, CartaoDto cartaoDto) throws LoginExpiradoException, CriptoException {
        var passageiro = this.iPassageiroBo.byHash(hash);
        if (passageiro == null) {
            throw new LoginExpiradoException();
        }

        try {
            var cartao = new Cartao();
            cartao.setMesExpiracao(cartaoDto.getMesExpiracao());
            cartao.setAnoExpiracao(Integer.valueOf(cartaoDto.getAnoExpiracao()));
            cartao.setCreditCardBrand(cartaoDto.getCreditCardBrand());
            cartao.setCreditCardNumber(encryptorAesGcmPassword.encrypt(cartaoDto.getNumero().getBytes(StandardCharsets.UTF_8)));
            cartao.setCvv(Integer.valueOf(cartaoDto.getCvv()));
            cartao.setHolder(cartaoDto.getHolder());
            cartao.setDefaultPayment(cartaoDto.getDefaultPayment());
            cartao.setTipoCartao(cartaoDto.getTipoCartao());
            cartao.setPassageiro(passageiro);

            return this.persist(cartao);
        } catch (Exception e) {
            throw new CriptoException();
        }

    }
}
