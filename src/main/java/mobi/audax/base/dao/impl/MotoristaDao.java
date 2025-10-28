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

import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IMotoristaDao;
import mobi.audax.base.dto.GanhosMotoristaMes;
import mobi.audax.base.dto.motorista.HistoricoMotoristaDto;
import mobi.audax.base.util.Consulta;
import org.hibernate.criterion.Order;
import org.hibernate.query.NativeQuery;

/**
 *
 * @author links
 */
@Repository
public class MotoristaDao extends AbstractHibernateDao<Motorista> implements IMotoristaDao {

    public MotoristaDao() {
        super(Motorista.class);
    }

    @Override
    public Motorista load(Long id) {
        var entity = super.load(id); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        if (entity != null) {
            entity.getRotas().size();
            entity.getDocumento().size();
        }
        return entity;
    }

    private Motorista by(String key, String value) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Motorista.class);
        var root = cq.from(Motorista.class);
        cq.where(cb.equal(cb.lower(root.get(key)), StringUtils.trimToEmpty(value).toLowerCase()));
        return getSingleResultOrNull(cq, (object) -> {
            var entity = (Motorista) object;
            if (entity != null) {
                entity.getRotas().size();
                entity.getDocumento().size();
            }
        });
    }

    @Override
    public Motorista byEmail(String email) {
        return this.by("email", email);
    }

    @Override
    public Motorista byHash(String hash) {
        return this.by("hash", hash);
    }

    @Override
    public List<Motorista> listSolicitante(Consulta consulta) {
        consulta.addAliasTable("pessoa", "pessoa");
        consulta.addOrder(Order.asc("pessoa.nome"));
        consulta.addCriterion(Restrictions.isNull("dateAceito"));
        return super.list(consulta);
    }

    @Override
    public List<Motorista> listAprovado(Consulta consulta) {
        consulta.addAliasTable("pessoa", "pessoa");
        consulta.addOrder(Order.asc("pessoa.nome"));
        consulta.addCriterion(Restrictions.isNotNull("dateAceito"));
        return super.list(consulta);
    }

    @Override
    public int quantidadeHistoricoViagem(Long id) {
        var count = 0;
        var sql = "SELECT COUNT(*) FROM documento "
                + "INNER JOIN motorista_documento ON motorista_documento.documento_id = documento.id "
                + "WHERE motorista_documento.motorista_id = :id";
        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id", id);
        var result = query.list();
        for (var object : result) {
            var tuple = (Object) object;
            count = ((BigInteger) tuple).intValue();
        }
        return count;
    }

    @Override
    public List<Motorista> listOnlines() {
        var sql = "SELECT "
                + "motorista.* "
                + "FROM motorista "
                + "INNER JOIN viagem ON viagem.motorista_id = motorista.id "
                + "WHERE concluido IS NOT true "
                + "GROUP BY motorista.id";
        return getCurrentSession().createNativeQuery(sql, Motorista.class).list();
    }

    @Override
    public List<Motorista> listCadastrados() {
        var sql = "SELECT * FROM motorista WHERE motorista.dateaceito IS NOT NULL";
        return getCurrentSession().createNativeQuery(sql, Motorista.class).list();
    }

    @Override
    public List<HistoricoMotoristaDto> listPaginacao(int limite, int paginacao, Long id) {
        List<HistoricoMotoristaDto> entitys = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append(
                "SELECT viagem.id,(ROTA.INICIO || ' <> ' || ROTA.FIM) as caminho, COUNT(VIAGEMPARADA.*) as paradas,\r\n"
                + "	ROTA.DISTANCIA,0,\r\n" + "	VIAGEM.DATEINICIO\r\n" + "FROM VIAGEM\r\n"
                + "INNER JOIN VIAGEMPARADA ON VIAGEMPARADA.VIAGEM_ID = VIAGEM.ID\r\n"
                + "INNER JOIN ROTA ON ROTA.ID = VIAGEM.ROTA_ID\r\n" + "WHERE VIAGEM.CONCLUIDO IS TRUE\r\n"
                + "	AND MOTORISTA_ID = ? and viagemparada.datemomentopassagem is not null\r\n"
                + "GROUP BY VIAGEM.ID,\r\n" + "	ROTA.ID\r\n" + "	offset ? limit ?");
        NativeQuery query = getCurrentSession().createSQLQuery(sql.toString());
        query.setParameter(1, id);

        if (paginacao == 1) {
            paginacao = 0;
        } else {
            paginacao = paginacao - 1;
            paginacao = paginacao * 10;
        }

        query.setParameter(2, paginacao);
        query.setParameter(3, limite);

        List result = query.list();
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            HistoricoMotoristaDto dto = new HistoricoMotoristaDto();
            dto.setId_viagem((tuple[0] == null ? 0 : (BigInteger) tuple[0]).longValue());
            dto.setRota(tuple[1] == null ? "" : ((String) tuple[1]));
            dto.setParadas(tuple[2] == null ? 0 : ((BigInteger) tuple[2]).intValue());
            dto.setDistancia(tuple[3] == null ? 0 : ((Integer) tuple[3]));
            dto.setLucro(tuple[4] == null ? 0 : ((Integer) tuple[4]));
            dto.setData_viagem(tuple[5] == null ? null : ((Date) tuple[5]));
            entitys.add(dto);
        }

        return entitys;
    }

    @Override
    public GanhosMotoristaMes ganhosMes(Long id_motorista) {
        StringBuilder sql = new StringBuilder();

        sql.append("SELECT ");
        sql.append("sum(passagem.valor) AS valormes,count(*), ");
        sql.append("(\r\n" + "	SELECT \r\n" + "	cast(array_agg((\r\n" + "	CASE WHEN \r\n"
                + "		(EXTRACT(week FROM dateconclusao)) =(EXTRACT(week FROM current_date))\r\n" + "		then \r\n"
                + "		(EXTRACT(day FROM dateconclusao))\r\n" + "		end\r\n" + "		) ) as varchar)\r\n"
                + "	\r\n" + "	FROM VIAGEM\r\n"
                + "INNER JOIN PASSAGEIRO_VIAGEM ON VIAGEM.ID = PASSAGEIRO_VIAGEM.ID\r\n"
                + "inner join motorista ON motorista.id = VIAGEM.motorista_id\r\n"
                + "inner join viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradaembarque_id\r\n"
                + "left join passagem ON passagem.id = PASSAGEIRO_VIAGEM.passagem_id\r\n"
                + "where viagem.motorista_id=:id\r\n"
                + "and (EXTRACT(week FROM dateconclusao)) =(EXTRACT(week FROM current_date))\r\n"
                + "	group by dateconclusao\r\n" + ") as t,\r\n" + "");
        sql.append("(\r\n" + "SELECT \r\n" + "sum(passagem.valor)\r\n" + "FROM VIAGEM\r\n"
                + "INNER JOIN PASSAGEIRO_VIAGEM ON VIAGEM.ID = PASSAGEIRO_VIAGEM.ID\r\n"
                + "inner join motorista ON motorista.id = VIAGEM.motorista_id\r\n"
                + "inner join viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradaembarque_id\r\n"
                + "left join passagem ON passagem.id = PASSAGEIRO_VIAGEM.passagem_id\r\n"
                + "where viagem.motorista_id=:id\r\n"
                + "and (EXTRACT(week FROM dateconclusao)) =(EXTRACT(week FROM current_date))\r\n"
                + "GROUP BY motorista.id\r\n" + ") AS valorsemana\r\n" + "");
        sql.append("\r\n" + "FROM VIAGEM\r\n" + "INNER JOIN PASSAGEIRO_VIAGEM ON VIAGEM.ID = PASSAGEIRO_VIAGEM.ID\r\n"
                + "inner join motorista ON motorista.id = VIAGEM.motorista_id\r\n"
                + "inner join viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradaembarque_id\r\n"
                + "left join passagem ON passagem.id = PASSAGEIRO_VIAGEM.passagem_id\r\n" + "\r\n"
                + "where viagem.motorista_id=:id\r\n"
                + "--and (EXTRACT(MONTH FROM dateconclusao)) =(EXTRACT(MONTH FROM current_date))\r\n"
                + "GROUP BY motorista.id");
        List result = getCurrentSession().createNativeQuery(sql.toString()).setParameter("id", id_motorista).list();
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            GanhosMotoristaMes ganhosMotoristaMes = new GanhosMotoristaMes();
            if (tuple[0] != null) {
                ganhosMotoristaMes.setValorMes((Double) tuple[0]);
            }
            if (tuple[1] != null) {
                ganhosMotoristaMes.setViagensMes(((BigInteger) tuple[1]).intValue());
            }
            if (tuple[3] != null) {

                ganhosMotoristaMes.setValorSemana((Double) tuple[3]);
            }
            if (tuple[2] != null) {
                String dias = (String) tuple[2];
                // TODO: Olhar esse problema
//                ganhosMotoristaMes.setDiasTrabalhadoSemana(((String) tuple[2]).substring(0,));
            }
            return ganhosMotoristaMes;
        }
        return null;
    }

    @Override
    public List<Motorista> aprovados() {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Motorista.class);
        var root = cq.from(Motorista.class);
        cq.where(
                cb.isNotNull(root.get("dateAceito"))
        );
        return getResultList(cq);
    }

}
