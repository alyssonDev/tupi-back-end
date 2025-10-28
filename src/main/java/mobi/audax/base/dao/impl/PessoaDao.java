/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Pessoa;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IPessoaDao;

/**
 *
 * @author links
 */
@Repository
public class PessoaDao extends AbstractHibernateDao<Pessoa> implements IPessoaDao {

	public PessoaDao() {
		super(Pessoa.class);
	}

}
