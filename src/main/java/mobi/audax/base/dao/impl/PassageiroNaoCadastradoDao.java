/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.OcorrenciaMotorista;
import mobi.audax.base.bean.PassageiroNaoCadastrado;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IPassageiroNaoCadastradoDao;
import mobi.audax.base.database.table.Query;

@Repository
public class PassageiroNaoCadastradoDao extends AbstractHibernateDao<PassageiroNaoCadastrado>
		implements IPassageiroNaoCadastradoDao {

	public PassageiroNaoCadastradoDao() {
		super(PassageiroNaoCadastrado.class);
	}

	@Override
	public PassageiroNaoCadastrado persist(PassageiroNaoCadastrado passageiroNaoCadastrado) {
		var valores = new ArrayList<String>();

		valores.add(passageiroNaoCadastrado.getPassageiroViagem().getId().toString());
		valores.add("'" + passageiroNaoCadastrado.getNome() + "'");
		valores.add(String.valueOf(passageiroNaoCadastrado.getDocumento()));

		var sql = Query.insert(PassageiroNaoCadastrado.class, Query.allFileds(PassageiroNaoCadastrado.class),
				valores.stream().collect(Collectors.joining(",")));
		
		getCurrentSession().createNativeQuery(sql).executeUpdate();
		return passageiroNaoCadastrado;
	}

}