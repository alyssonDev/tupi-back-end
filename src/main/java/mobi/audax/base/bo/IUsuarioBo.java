/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.List;
import java.util.Set;

import mobi.audax.base.bean.Usuario;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.SenhaException;

/**
 *
 * @author links
 */
public interface IUsuarioBo extends IOperations<Usuario> {

	Usuario persistOrThrow(Usuario usuario) throws Exception;

	Usuario byEmail(String email) throws Exception;

	Usuario byHash(String hash);

	Usuario login(String email, String senha) throws LoginException, SenhaException;

}
