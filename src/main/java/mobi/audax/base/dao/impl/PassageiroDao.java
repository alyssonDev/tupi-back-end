package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.coordenada.Coordenada;
import mobi.audax.base.dao.IPassageriroDao;
import mobi.audax.base.dto.ConfirmPaymentPixDTO;
import mobi.audax.base.dto.rota.CoordenadaDto;

@Repository
public class PassageiroDao extends AbstractHibernateDao<Passageiro> implements IPassageriroDao {

    public PassageiroDao() {
        super(Passageiro.class);

    }

    private Passageiro by(String key, String value) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Passageiro.class);
        var root = cq.from(Passageiro.class);
        cq.where(cb.equal(cb.lower(root.get(key)), StringUtils.trimToEmpty(value).toLowerCase()));
        return getSingleResultOrNull(cq);
    }

    @Override
    public Passageiro byEmail(String email) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Passageiro.class);
        var root = cq.from(Passageiro.class);
        cq.where(
                cb.equal(cb.lower(root.get("email")), StringUtils.trimToEmpty(email).toLowerCase()),
                cb.or(
                        cb.isNull(root.get("fireBaseId")),
                        cb.equal(cb.trim(root.get("fireBaseId")), "")
                )
        );
        return getSingleResultOrNull(cq);
    }

    @Override
    public Passageiro byHash(String hash) {
        return this.by("hash", hash);
    }

    @Override
    public Passageiro byFireBaseId(String fireBaseId) {
        return this.by("fireBaseId", fireBaseId);
    }

    @Override
    public List<CoordenadaDto> viagensFrequentes(Long id_passageiro) {
        List<CoordenadaDto> list = new ArrayList<>();
        var sql = new StringBuilder();
        sql.append("SELECT ")
                .append("CAST(parada.GEOPOSICAO AS VARCHAR), parada.nome ")
                .append("FROM passageiro ")
                .append("INNER JOIN passageiro_viagem ON passageiro.ID = passageiro_viagem.PASSAGEIRO_ID ")
                .append("INNER JOIN viagemparada ON viagemparada.ID = passageiro_viagem.paradaembarque_ID ")
                .append("INNER JOIN parada ON parada.ID = viagemparada.PARADA_ID ")
                .append("WHERE passageiro.id = :id_passageiro ")
                .append("LIMIT 4");

        var query = getCurrentSession().createSQLQuery(sql.toString());
        query.setParameter("id_passageiro", id_passageiro);
        var result = query.list();
        for (var iter = result.iterator(); iter.hasNext();) {
            var tuple = (Object[]) iter.next();

            var dto = Coordenada.stringToCoordenadaDto((String) tuple[0]);
            dto.setNome((String) tuple[1]);
            list.add(dto);
        }
        return list;
    }
    
    @Override
    public ConfirmPaymentPixDTO findPushIdEndPassagemIdByEmail(String email) {
        String sql = "SELECT " +
                " passagem.ID as passagemId, passageiro.PUSHID as pushId " +
                "FROM passageiro " +
                "INNER JOIN passageiro_viagem ON passageiro.ID = passageiro_viagem.PASSAGEIRO_ID " +
                "INNER JOIN passagem ON passagem.ID = passageiro_viagem.PASSAGEM_ID " +
                "WHERE passageiro.email = :email AND passagem.pago = FALSE AND passageiro_viagem.cancelou = FALSE";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("email", email);
        var result = query.getResultList();
        if (result != null && !result.isEmpty()) {
            var tuple = (Object[]) result.get(0);

            return ConfirmPaymentPixDTO.builder()
                    .passagemId((BigInteger) tuple[0])
                    .pushId((String) tuple[1])
                    .build();
        } else {
            return null;
        }
    }

}
