/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bo.IPassagemBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IPassagemDao;

@Service
public class PassagemBo extends AbstractService<Passagem> implements IPassagemBo {

	@Autowired
	private IPassagemDao dao;

	@Override
	protected IOperations<Passagem> getDao() {
		return dao;
	}


}
