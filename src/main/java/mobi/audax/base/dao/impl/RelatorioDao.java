/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.transaction.Transactional;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.NativeQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import mobi.audax.base.dto.ConsultaRelatorioDto;
import mobi.audax.base.dto.RelatorioPagamentoDto;
import mobi.audax.base.dto.RelatorioViagemDto;

@Transactional
@Repository
public class RelatorioDao {

	@Autowired
	protected SessionFactory sessionFactory;

	public int listViagemPaginas(ConsultaRelatorioDto consultaRelatorio) {
		List<RelatorioViagemDto> viagens = new ArrayList<RelatorioViagemDto>();
		StringBuilder sql = new StringBuilder();
		sql.append("select count(viagem.id) ");
		sql.append("from viagem ");
		sql.append("inner join motorista ON motorista.id = viagem.motorista_id ");
		sql.append("inner join pessoa ON pessoa.id = motorista.pessoa_id ");
		sql.append("where ");
		if (consultaRelatorio.getPesquisa() != null) {
			sql.append("pessoa.nome LIKE '%" + consultaRelatorio.getPesquisa() + "%' ");
			sql.append(" AND ");
		}
		if (consultaRelatorio.getFiltroInicio() != null && consultaRelatorio.getFiltroFim() != null) {
			sql.append("(dateconclusao ").append(" BETWEEN Date('" + consultaRelatorio.getFiltroInicio()
					+ "') AND Date('" + consultaRelatorio.getFiltroFim() + "') )");
			sql.append(" AND ");
		}
		sql.append("concluido is true ");

		NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
		List result = query.list();
		for (Object object : result) {
			Object tuple = (Object) object;
			return ((BigInteger) tuple).intValue();
		}
		return 0;
	}

	public List<RelatorioViagemDto> listViagem(ConsultaRelatorioDto consultaRelatorio) {
		List<RelatorioViagemDto> viagens = new ArrayList<RelatorioViagemDto>();
		StringBuilder sql = new StringBuilder();
		sql.append("select viagem.id,rota.inicio,rota.fim,pessoa.nome ,VIAGEM.dateconclusao ");
		sql.append("from viagem ");
		sql.append("inner join motorista ON motorista.id = viagem.motorista_id ");
		sql.append("inner join pessoa ON pessoa.id = motorista.pessoa_id ");
		sql.append("inner join rota ON rota.id = VIAGEM.rota_id ");
		sql.append("where ");
		if (consultaRelatorio.getPesquisa() != null) {
			sql.append("pessoa.nome LIKE '%" + consultaRelatorio.getPesquisa() + "%' ");
			sql.append(" AND ");
		}
		if (consultaRelatorio.getFiltroInicio() != null && consultaRelatorio.getFiltroFim() != null) {
			sql.append("(dateconclusao ").append(" BETWEEN Date('" + consultaRelatorio.getFiltroInicio()
					+ "') AND Date('" + consultaRelatorio.getFiltroFim() + "') )");
			sql.append(" AND ");
		}
		sql.append("concluido is true ");
		sql.append(" OFFSET " + consultaRelatorio.getPaginaAtualSql());
		sql.append(" limit 10");
		System.out.println(sql.toString());
		NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
		List result = query.list();
		for (Object object : result) {
			Object[] tuple = (Object[]) object;
			DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

			RelatorioViagemDto dto = new RelatorioViagemDto();
			dto.setId(((BigInteger) tuple[0]).longValue());

			dto.setPercurso(((String) tuple[1]) + " " + ((String) tuple[2]));
			dto.setMotorista(((String) tuple[3]));
			if (tuple[4] != null) {
				dto.setData(formatter.format((Date) tuple[4]));
			}
			viagens.add(dto);
		}
		System.out.println(viagens.size());
		System.out.println(viagens.get(0).getId());
		return viagens;
	}

	public int listPagamentoPaginas(ConsultaRelatorioDto consultaRelatorio) {
		List<RelatorioPagamentoDto> pagamentos = new ArrayList<RelatorioPagamentoDto>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT count(passageiro.id) ");
		sql.append("from PASSAGEIRO_VIAGEM ");
		sql.append("INNER JOIN VIAGEMPARADA ON VIAGEMPARADA.ID = PASSAGEIRO_VIAGEM.PARADAEMBARQUE_ID ");
		sql.append("inner join viagem ON viagem.id = VIAGEMPARADA.viagem_id ");
		sql.append("inner join passageiro ON passageiro.id = PASSAGEIRO_VIAGEM.passageiro_id ");
		sql.append("inner join pessoa ON pessoa.id = passageiro.pessoa_id ");
		sql.append("inner join rota ON rota.id = VIAGEM.rota_id ");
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
		NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
		List result = query.list();
		for (Object object : result) {
			Object tuple = (Object) object;
			return ((BigInteger) tuple).intValue();
		}
		return 0;
	}

	public List<RelatorioPagamentoDto> listPagamento(ConsultaRelatorioDto consultaRelatorio) {
		List<RelatorioPagamentoDto> pagamentos = new ArrayList<RelatorioPagamentoDto>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT PASSAGEIRO_VIAGEM.id,rota.inicio,rota.fim,pessoa.nome ,VIAGEM.dateconclusao ");
		sql.append("from PASSAGEIRO_VIAGEM ");
		sql.append("INNER JOIN VIAGEMPARADA ON VIAGEMPARADA.ID = PASSAGEIRO_VIAGEM.PARADAEMBARQUE_ID ");
		sql.append("inner join viagem ON viagem.id = VIAGEMPARADA.viagem_id ");
		sql.append("inner join passageiro ON passageiro.id = PASSAGEIRO_VIAGEM.passageiro_id ");
		sql.append("inner join pessoa ON pessoa.id = passageiro.pessoa_id ");
		sql.append("inner join rota ON rota.id = VIAGEM.rota_id ");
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
			Object[] tuple = (Object[]) object;
			DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

			RelatorioPagamentoDto dto = new RelatorioPagamentoDto();
			dto.setId(((BigInteger) tuple[0]).longValue());

			dto.setPercurso(((String) tuple[1]) + " " + ((String) tuple[2]));
			dto.setPassageiro(((String) tuple[3]));
			if (tuple[4] != null) {
				dto.setData(formatter.format((Date) tuple[4]));
			}

			pagamentos.add(dto);
		}
		return pagamentos;
	}

	protected final Session getCurrentSession() {
		return sessionFactory.getCurrentSession();
	}

	public RelatorioViagemDto viagemRelatorio(String id) {
		StringBuilder sql = new StringBuilder();
		sql.append(
				"SELECT rota.inicio,rota.fim,rota.distancia,pessoa.nome, veiculo.placa,VIAGEM.dateconclusao, viagem.concluidoantesdestino\n"
						+ "FROM VIAGEM\n" + "INNER JOIN MOTORISTA ON MOTORISTA.ID = VIAGEM.MOTORISTA_ID\n"
						+ "inner join veiculo ON veiculo.id = MOTORISTA.veiculo_id\n"
						+ "INNER JOIN PESSOA ON PESSOA.ID = MOTORISTA.PESSOA_ID\n"
						+ "inner join rota ON rota.id = VIAGEM.rota_id Where ");
		sql.append("concluido is true and VIAGEM.id=?");
		System.out.println(sql.toString());
		NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
		query.setParameter(1, Long.valueOf(id));
		List result = query.list();

		for (Object object : result) {
			Object tuple[] = (Object[]) object;
			DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

			RelatorioViagemDto dto = new RelatorioViagemDto();
			dto.setPercurso(((String) tuple[0]) + " " + ((String) tuple[1]));
			dto.setDistancia(((Integer) tuple[2]).toString());
			dto.setMotorista(((String) tuple[3]));
			dto.setPlaca(((String) tuple[4]));
			if (tuple[5] != null) {
				dto.setData(formatter.format((((Date) tuple[5]))));
			}
			dto.setConcluidoAntesDestino(((Boolean) tuple[6]).toString());
			return dto;
		}
		return null;
	}

	public RelatorioPagamentoDto pagamentoRelatorio(String id) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT rota.inicio,rota.fim,rota.distancia,pessoa.nome, VIAGEM.dateconclusao, passagem.valor \n"
				+ "FROM PASSAGEIRO_VIAGEM\n"
				+ "INNER JOIN VIAGEMPARADA ON VIAGEMPARADA.ID = PASSAGEIRO_VIAGEM.PARADAEMBARQUE_ID\n"
				+ "INNER JOIN VIAGEM ON VIAGEM.ID = VIAGEMPARADA.VIAGEM_ID\n"
				+ "INNER JOIN PASSAGEIRO ON PASSAGEIRO.ID = PASSAGEIRO_VIAGEM.PASSAGEIRO_ID\n"
				+ "INNER JOIN PESSOA ON PESSOA.ID = PASSAGEIRO.PESSOA_ID\n"
				+ "inner join rota ON rota.id = VIAGEM.rota_id\n"
				+ "inner join passagem ON passagem.id = PASSAGEIRO_VIAGEM.passagem_id\n"
				+ "WHERE VIAGEM.CONCLUIDO IS TRUE and ");
		sql.append("PASSAGEIRO_VIAGEM.id=?");
		System.out.println(sql.toString());
		NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
		query.setParameter(1, Long.valueOf(id));
		List result = query.list();

		for (Object object : result) {
			Object tuple[] = (Object[]) object;
			DateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

			RelatorioPagamentoDto dto = new RelatorioPagamentoDto();
			dto.setPercurso(((String) tuple[0]) + " " + ((String) tuple[1]));
			dto.setDistancia(((Integer) tuple[2]).toString());
			dto.setPassageiro(((String) tuple[3]));
			if (tuple[4] != null) {
				dto.setData(formatter.format((((Date) tuple[4]))));
			}
			dto.setPassageiro(((Double) tuple[5]).toString());

			return dto;
		}
		return null;
	}

}
