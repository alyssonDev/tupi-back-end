/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Pessoa;
import mobi.audax.base.bo.IPessoaBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IPessoaDao;

/**
 *
 * @author links
 */
@Service
public class PessoaBo extends AbstractService<Pessoa> implements IPessoaBo {

	@Autowired
	private IPessoaDao dao;

	@Override
	protected IOperations<Pessoa> getDao() {
		return dao;
	}

}
