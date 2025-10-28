/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.List;

import mobi.audax.base.bean.Cartao;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.CartaoDto;
import mobi.audax.base.exception.AccessDeniedException;
import mobi.audax.base.exception.CriptoException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.LoginExpiradoException;

/**
 *
 * @author links
 */
public interface ICartaoBo extends IOperations<Cartao> {

    void updateOrThrow(Long id, String hash, Cartao cartao) throws EntityNotFoundException, LoginExpiradoException, AccessDeniedException, CriptoException;

    List<Cartao> listAllByPassageiroHash(String hash);

	String FindCreditCardTokenById(Long id);
	
	Cartao validarNovoCartao(String hash, CartaoDto cartaoDto) throws LoginExpiradoException, CriptoException;
}
