/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import mobi.audax.base.bean.PassageiroNaoCadastrado;
import mobi.audax.base.bo.IPassageiroNaoCadastradoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IPassageiroNaoCadastradoDao;

@Service
public class PassageiroNaoCadastradoBo extends AbstractService<PassageiroNaoCadastrado>
		implements IPassageiroNaoCadastradoBo {

	@Autowired
	private IPassageiroNaoCadastradoDao dao;

	@Override
	protected IOperations<PassageiroNaoCadastrado> getDao() {
		return dao;
	}

	@Override
	public PassageiroNaoCadastrado persist(PassageiroNaoCadastrado passageiroNaoCadastrado) {
		return dao.persist(passageiroNaoCadastrado);
	}
}