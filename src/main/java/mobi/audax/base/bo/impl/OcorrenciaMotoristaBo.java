/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.OcorrenciaMotorista;
import mobi.audax.base.bo.IOcorrenciaMotoristaBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IOcorrenciaMotoristaDao;

@Service
public class OcorrenciaMotoristaBo extends AbstractService<OcorrenciaMotorista> implements IOcorrenciaMotoristaBo {

	@Autowired
	private IOcorrenciaMotoristaDao dao;

	@Override
	protected IOperations<OcorrenciaMotorista> getDao() {
		return dao;
	}

	@Override
	public void persist(Long id_ocorrencia, Long id_motorista) {
		dao.persist(id_ocorrencia, id_motorista);
	}
}