/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import mobi.audax.base.bean.OcorrenciaMotorista;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IOcorrenciaMotoristaBo extends IOperations<OcorrenciaMotorista> {
	public void persist(Long id_ocorrencia,Long id_motorista);

}
