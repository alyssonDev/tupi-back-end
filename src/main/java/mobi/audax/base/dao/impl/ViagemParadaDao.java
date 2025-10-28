/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import mobi.audax.base.bean.ViagemParada;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IViagemParadaDao;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;

@Repository
public class ViagemParadaDao extends AbstractHibernateDao<ViagemParada> implements IViagemParadaDao {

    public ViagemParadaDao() {
        super(ViagemParada.class);
    }

    @Override
    public ViagemParada iniciarViagem(@NotNull ViagemParada viagemParada) {
        var sql = "INSERT INTO ViagemParada(parada_id, viagem_id) VALUES(?, ?) RETURNING id";

        var lista = getCurrentSession()
                .createNativeQuery(sql)
                .setParameter(1, viagemParada.getParada().getId())
                .setParameter(2, viagemParada.getViagem().getId())
                .getResultList();
        viagemParada.setId(((BigInteger) lista.get(0)).longValue());
        return viagemParada;
    }

    @Override
    public ViagemParada getPorViagem(Long id_viagem, Long id_parada) {
        var sql = "FROM ViagemParada WHERE parada.id = :IDPARADA AND viagem.id = :IDVIAGEM";
        var result = getCurrentSession().createQuery(sql, ViagemParada.class)
                .setParameter("IDPARADA", id_parada)
                .setParameter("IDVIAGEM", id_viagem).getResultList();
        if (!result.isEmpty()) {
            return result.get(0);
        }
        return null;
    }

    @Override
    public void passouNaParada(@NotNull ViagemParada viagemParada) {
        var sql = "UPDATE viagemparada SET datemomentopassagem = ? WHERE ID= ? ";
        getCurrentSession().createNativeQuery(sql)
                .setParameter(1, viagemParada.getDateMomentoPassagem())
                .setParameter(2, viagemParada.getId())
                .executeUpdate();
    }

}
