/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.hibernate.SQLQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.object.SqlQuery;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bean.Historico;
import mobi.audax.base.bean.Pessoa;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IHistoricoDao;
import mobi.audax.base.dao.IPessoaDao;

/**
 *
 * @author links
 */
@Repository
public class HistoricoDao extends AbstractHibernateDao<Historico> implements IHistoricoDao {
	@Autowired
	private IMotoristaBo motoristaBo;
	
	public HistoricoDao() {
		super(Historico.class);
	}

	@Override
	public List<Historico> listPorPassageiro(Long id) {
		List<Historico> historicos = new ArrayList<Historico>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT id, data, historico, quantidadeviagens, valor, motorista_id FROM historico WHERE passageiro_id = :id");
		SQLQuery query = getCurrentSession().createSQLQuery(sql.toString());
		query.setParameter("id", id);
		List result = query.list();
		for (Object object : result) {
			Object[] tuple = (Object[]) object;
			Historico historico = new Historico();
			historico.setId(Long.valueOf(((BigInteger) tuple[0]).longValue()));
			historico.setData((Date) tuple[1]);
			historico.setHistorico((String) tuple[2]);
			historico.setQuantidadeViagens((Integer) tuple[3]);
			historico.setValor((Double) tuple[4]);
			historico.setMotorista(motoristaBo.load(Long.valueOf(((BigInteger) tuple[5]).longValue())));
			
			historicos.add(historico);
			
		}
		
		
		return historicos;
	}


	@Override
	public List<Historico> loadByPassageiro(Long id) {
		List<Historico> historicos = new ArrayList<Historico>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT passageiro_viagem.id, passageiro_viagem.datedesembarque, viagem.motorista_id\r\n"
				+ "FROM PASSAGEIRO_VIAGEM\r\n"
				+ "INNER JOIN VIAGEMPARADA ON PASSAGEIRO_VIAGEM.VIAGEMPARADA_ID = VIAGEMPARADA.ID\r\n"
				+ "INNER JOIN VIAGEM ON VIAGEM.ID = VIAGEMPARADA.VIAGEM_ID\r\n"
				+ "INNER JOIN MOTORISTA ON MOTORISTA.ID = VIAGEM.MOTORISTA_ID\r\n"
				+ "WHERE PASSAGEIRO_VIAGEM.PASSAGEIRO_ID =: id");
		SQLQuery query = getCurrentSession().createSQLQuery(sql.toString());
		query.setParameter("id", id);
		List result = query.list();
		for (Object object : result) {
			Object tuple = (Object) object;

			historicos.add(load(((BigInteger) tuple).longValue()));

		}

		return historicos;
	}
	
	

}
