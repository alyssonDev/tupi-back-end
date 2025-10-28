/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.OcorrenciaPassageiro;
import mobi.audax.base.bo.IOcorrenciaPassageiroBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IOcorrenciaPassageiroDao;

@Service
public class OcorrenciaPassageiroBo extends AbstractService<OcorrenciaPassageiro> implements IOcorrenciaPassageiroBo {

	@Autowired
	private IOcorrenciaPassageiroDao dao;

	@Override
	protected IOperations<OcorrenciaPassageiro> getDao() {
		return dao;
	}
	@Override
	public void persist(Long id_ocorrencia, Long id_entity) {
		dao.persist(id_ocorrencia, id_entity);
	}
}