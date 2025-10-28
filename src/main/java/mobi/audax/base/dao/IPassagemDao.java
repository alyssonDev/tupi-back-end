/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;
import mobi.audax.base.bean.Passagem;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IPassagemDao extends IOperations<Passagem> {

    
    List<Passagem> byIds(List<Long> ids);
    
    
}
