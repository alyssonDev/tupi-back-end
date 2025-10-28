/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import mobi.audax.base.bean.Parada;
import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IPrecoBaseDao extends IOperations<PrecoBase> {

	PrecoBase getLast();


}
