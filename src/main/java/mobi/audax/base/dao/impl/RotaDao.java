/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.CriteriaSpecification;
import org.hibernate.criterion.ProjectionList;
import org.hibernate.criterion.Projections;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Parada;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.coordenada.Coordenada;
import mobi.audax.base.dao.IRotaDao;
import mobi.audax.base.util.Consulta;

@Repository
public class RotaDao extends AbstractHibernateDao<Rota> implements IRotaDao {

    public RotaDao() {
        super(Rota.class);
    }

    @Override
    public Rota inserirOrUpdate(Rota entity) {
        String sql;
        if (entity.getId() == null) {
            sql = "INSERT INTO rota (inicio, fim, distancia, nome, deleted) VALUES (?, ?, ?, ?, ?) RETURNING ID;";
        } else {
            sql = "UPDATE rota SET inicio = ?, fim = ?, distancia = ?, nome = ?, deleted = ? WHERE id = ?";
        }

        System.out.println("is deleted : " + entity.isDeleted());

        var query = getCurrentSession().createNativeQuery(sql);
        query.setParameter(1, entity.getInicio());
        query.setParameter(2, entity.getFim());
        query.setParameter(3, entity.getDistancia());
        query.setParameter(4, entity.getNome());
        query.setParameter(5, entity.isDeleted());
        if (entity.getId() != null) {
            query.setParameter(6, entity.getId());
            query.executeUpdate();
        } else {
            var list = query.list();
            entity.setId(((BigInteger) list.get(0)).longValue());
        }

        query = getCurrentSession().createSQLQuery("DELETE FROM rota_parada WHERE rota_id = ?");
        query.setParameter(1, entity.getId());
        query.executeUpdate();

        entity.getParadas().forEach(parada -> {
            var nq = getCurrentSession().createNativeQuery("INSERT INTO rota_parada (rota_id, parada_id) VALUES (?, ?)");
            nq.setParameter(1, entity.getId());
            nq.setParameter(2, parada.getId());
            nq.executeUpdate();
        });
        return entity;
    }

    @Override
    public Set<Rota> listTodas() {
        return this.listByMotorista(null);
    }

    @Override
    public Set<Rota> listByMotorista(Long id) {
        var rotas = new HashSet<Rota>();

        var sql = "SELECT " +
                "rota.id, rota.distancia, rota.inicio, rota.fim, rota.nome, " +
                "ARRAY_TO_STRING(ARRAY_AGG((parada.geoposicao)),'/'), " +
                "ARRAY_TO_STRING(ARRAY_AGG(parada.id),'/') as ids, " +
                "ARRAY_TO_STRING(ARRAY_AGG(parada.nome),'/') as stops " +
                "FROM ROTA " +
                "LEFT JOIN ROTA_PARADA ON ROTA_PARADA.ROTA_ID = ROTA.ID " +
                "LEFT JOIN PARADA ON PARADA.ID = ROTA_PARADA.PARADA_ID ";
        if (id != null) {
            sql += "INNER JOIN motorista_rota ON motorista_rota.rota_id = ROTA.id ";
        }
        sql += "WHERE rota.deleted = FALSE ";
        if (id != null) {
            sql += "AND motorista_rota.motorista_id=:id ";
        }
        sql += "GROUP BY rota.id, rota.distancia, rota.inicio, rota.fim, rota.nome";


        var query = getCurrentSession().createSQLQuery(sql);
        if (id != null) {
            query.setParameter("id", id);
        }
        var result = query.list();

        for (var object : result) {
            var tuple = (Object[]) object;

            var idRota = (BigInteger) tuple[0];
            var distancia = (Integer) tuple[1];
            var inicio = (String) tuple[2];
            var fim = (String) tuple[3];
            var nome = (String) tuple[4];
            var coordsParadas = (String) tuple[5];
            var idParadas = (String) tuple[6];
            var nomeParadas = (String) tuple[7];


            var paradas = new ArrayList<Parada>();
            Arrays.asList(coordsParadas.split("/")).forEach(paradaStr -> {
                if (StringUtils.isNotBlank(paradaStr)) {
                    var parada = new Parada();
                    parada.setGeoPosicao(Coordenada.coordinateToPointer(paradaStr));
                    paradas.add(parada);
                }
            });

            var ids = idParadas.split("/");
            var nomes = nomeParadas.split("/");
            for (int i = 0; i < paradas.size(); i++) {
                var p = paradas.get(i);
                p.setId(Long.valueOf(ids[i]));
                p.setNome(nomes[i]);
            }

            var rota = new Rota();
            rota.setDistancia(distancia);
            rota.setInicio(inicio);
            rota.setFim(fim);
            rota.setNome(nome);
            rota.setParadas(paradas);
            rota.setId(idRota.longValue());
            rota.setGeoInicio(rota.getParadas().get(0).getGeoPosicao());
            rota.setGeoFim(rota.getParadas().get(rota.getParadas().size() - 1).getGeoPosicao());
            rotas.add(rota);
        }
        return rotas;
    }

    @Override
    public void queroRota(int id_rota, int id_motorista) {
        getCurrentSession()
                .createNativeQuery("INSERT INTO motorista_rota(motorista_id,rota_id) VALUES(?,?);")
                .setParameter(1, id_motorista)
                .setParameter(2, id_rota)
                .executeUpdate();
    }

    @Override
    public Motorista minhaRota(int id_rota, int id_motorista) {
        var list = getCurrentSession()
                .createNativeQuery("Select motorista_id from motorista_rota where motorista_id=? and rota_id=?")
                .setParameter(1, id_motorista)
                .setParameter(2, id_rota).list();
        if (!list.isEmpty()) {
            return new Motorista();
        }
        return null;
    }

    @Override
    public boolean paradaNaViagem(Long id_viagem, Long id_parada) {
        var list = getCurrentSession()
                .createNativeQuery("SELECT * FROM rota_parada WHERE rota_id=? AND parada_id=?")
                .setParameter(1, id_viagem)
                .setParameter(2, id_parada)
                .list();
        return !list.isEmpty();
    }

    @Override
    public List<Parada> getLocation(Long id) {
        String sql = "SELECT " +
                "cast(VIAGEM.GEOMOVIMENTACAO as  varchar) " +
                "FROM VIAGEM " +
                "WHERE VIAGEM.MOTORISTA_ID =:ID " +
                "AND VIAGEM.CONCLUIDO IS NOT true " +
                "LIMIT 1 ";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("ID", id);
        var result = query.list();
        for (var object : result) {
            var tuple = (Object) object;
            tuple = ((String) tuple).substring(2);
            tuple = ((String) tuple).substring(0, ((String) tuple).length() - 2);
            var paradasStr = ((String) tuple).split("\".\"");
            List<Parada> paradas = new ArrayList<>();
            Arrays.asList(paradasStr).forEach(paradaStr -> {
                if (paradaStr.length() > 0) {
                    var parada = new Parada();
                    parada.setGeoPosicao(Coordenada.coordinateToPointer(paradaStr));
                    paradas.add(parada);
                }
            });
            return paradas;
        }
        return null;

    }

}
