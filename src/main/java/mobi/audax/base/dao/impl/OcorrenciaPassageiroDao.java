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
import mobi.audax.base.bean.OcorrenciaPassageiro;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IOcorrenciaPassageiroDao;
import mobi.audax.base.database.table.Query;

@Repository
public class OcorrenciaPassageiroDao extends AbstractHibernateDao<OcorrenciaPassageiro>
		implements IOcorrenciaPassageiroDao {

	public OcorrenciaPassageiroDao() {
		super(OcorrenciaPassageiro.class);
	}

	@Override
	public void persist(Long id_ocorrencia, Long id_entity) {
		List<String> valores = new ArrayList();

		valores.add(id_ocorrencia.toString());
		valores.add(id_entity.toString());

		String sql = Query.insert(OcorrenciaPassageiro.class, Query.allFileds(OcorrenciaPassageiro.class),
				valores.stream().collect(Collectors.joining(",")));

		getCurrentSession().createNativeQuery(sql).executeUpdate();
	}
}