/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import javax.transaction.Transactional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.NativeQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.google.common.base.Preconditions;

import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dto.ConsultaRelatorioDto;
import mobi.audax.base.dto.RelatorioPagamentoDto;
import mobi.audax.base.dto.RelatorioViagemDto;

@Transactional
@Repository
public class PagamentoDao {

	@Autowired
	protected SessionFactory sessionFactory;

	public List<RelatorioPagamentoDto> listPagamento(ConsultaRelatorioDto consultaRelatorio) {
		List<RelatorioPagamentoDto> pagamentos = new ArrayList<RelatorioPagamentoDto>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT passageiro.id ");
		sql.append("from PASSAGEIRO_VIAGEM ");
		sql.append("INNER JOIN VIAGEMPARADA ON VIAGEMPARADA.ID = PASSAGEIRO_VIAGEM.PARADAEMBARQUE_ID ");
		sql.append("inner join viagem ON viagem.id = VIAGEMPARADA.viagem_id ");
		sql.append("inner join passageiro ON passageiro.id = PASSAGEIRO_VIAGEM.passageiro_id ");
		sql.append("inner join pessoa ON pessoa.id = passageiro.pessoa_id ");
		sql.append("where ");
		if (consultaRelatorio.getPesquisa() != null) {
			sql.append("pessoa.nome LIKE '%" + consultaRelatorio.getPesquisa() + "%' ");
			sql.append(" AND ");
		}
		if (consultaRelatorio.getFiltroInicio() != null && consultaRelatorio.getFiltroFim() != null) {
			sql.append("(viagem.dateconclusao ").append(" BETWEEN Date('" + consultaRelatorio.getFiltroInicio()
					+ "') AND Date('" + consultaRelatorio.getFiltroFim() + "') )");
			sql.append(" AND ");
		}
		sql.append("viagem.concluido is true ");
		sql.append(" OFFSET " + consultaRelatorio.getPaginaAtualSql());
		sql.append(" limit 10");
		System.out.println(sql.toString());
		NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
		List result = query.list();
		for (Object object : result) {
			Object tuple = (Object) object;
			RelatorioPagamentoDto dto = new RelatorioPagamentoDto();
			dto.setPercurso(((BigInteger) tuple).toString());

			pagamentos.add(dto);
		}
		return pagamentos;
	}

	protected final Session getCurrentSession() {
		return sessionFactory.getCurrentSession();
	}

}
