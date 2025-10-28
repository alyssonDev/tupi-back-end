/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import mobi.audax.base.bean.OcorrenciaPassageiro;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IOcorrenciaPassageiroDao extends IOperations<OcorrenciaPassageiro> {

	void persist(Long id_ocorrencia, Long id_entity);

}
