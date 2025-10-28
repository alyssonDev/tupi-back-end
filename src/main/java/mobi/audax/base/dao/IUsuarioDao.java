/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;
import java.util.Set;

import mobi.audax.base.bean.Usuario;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IUsuarioDao extends IOperations<Usuario> {

    Usuario byEmail(String email);

    Usuario byHash(String hash);
    

}
