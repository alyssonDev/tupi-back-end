/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Ocorrencia;
import mobi.audax.base.bo.IOcorrenciaBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IOcorrenciaDao;

@Service
public class OcorrenciaBo extends AbstractService<Ocorrencia> implements IOcorrenciaBo {

	@Autowired
	private IOcorrenciaDao dao;

	@Override
	protected IOperations<Ocorrencia> getDao() {
		return dao;
	}
}