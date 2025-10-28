/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Endereco;
import mobi.audax.base.bo.IEnderecoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IEnderecoDao;

/**
 *
 * @author links
 */
@Service
public class EnderecoBo extends AbstractService<Endereco> implements IEnderecoBo {

	@Autowired
	private IEnderecoDao dao;

	@Override
	protected IOperations<Endereco> getDao() {
		return dao;
	}

}
