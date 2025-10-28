/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import mobi.audax.base.bean.*;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.bo.IPassagemBo;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.coordenada.Coordenada;
import mobi.audax.base.dao.IPassageiroViagemDao;
import mobi.audax.base.dto.HistoricoDto;
import mobi.audax.base.dto.ProximoParadaDto;
import mobi.audax.base.dto.passageiro.HistoricoPassageiroDto;
import mobi.audax.base.util.LogUtil;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class PassageiroViagemDao extends AbstractHibernateDao<PassageiroViagem> implements IPassageiroViagemDao {

    @Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IPassagemBo passagemBo;
    @Autowired
    private SystemProperties systemProperties;

    public PassageiroViagemDao() {
        super(PassageiroViagem.class);
    }

    @Override
    public List<HistoricoDto> loadByPassageiro(Long id) {
        var historico = new ArrayList<HistoricoDto>();
        var sql = "SELECT passageiro_viagem.id, viagem.motorista_id "
                + "FROM PASSAGEIRO_VIAGEM "
                + "INNER JOIN VIAGEMPARADA ON PASSAGEIRO_VIAGEM.paradaembarque_id = VIAGEMPARADA.ID "
                + "INNER JOIN VIAGEM ON VIAGEM.ID = VIAGEMPARADA.VIAGEM_ID "
                + "INNER JOIN MOTORISTA ON MOTORISTA.ID = VIAGEM.MOTORISTA_ID "
                + "WHERE PASSAGEIRO_VIAGEM.PASSAGEIRO_ID = :ID";
        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("ID", id);
        var result = query.list();
        for (var object : result) {
            var tuple = (Object[]) object;
            var historicoDto = new HistoricoDto();
            historicoDto.setId(((BigInteger) tuple[0]).longValue());
            historico.add(historicoDto);
        }
        return historico;
    }

    @Override
    public List<HistoricoDto> listPaginacaoHistorico(int limite, int paginacao, Long id) {
        if (paginacao == 1) {
            paginacao = 0;
        } else {
            paginacao = paginacao - 1;
            paginacao = (paginacao * 10) + 1;
        }

        var historico = new ArrayList<HistoricoDto>();
        var sql = "SELECT "
                + "pessoa.nome AS nome_motorista, "
                + "CAST(5 AS DOUBLE PRECISION) AS valor_viagem, "
                + "PASSAGEIRO_VIAGEM.DATEDESEMBARQUE, "
                + "PASSAGEIRO_VIAGEM.ID "
                + "FROM PASSAGEIRO_VIAGEM "
                + "INNER JOIN MOTORISTA ON PESSOA_ID = MOTORISTA.ID "
                + "INNER JOIN PESSOA ON PESSOA.ID = MOTORISTA.ID "
                + "inner join viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradaembarque_id "
                + "inner join viagem ON viagem.id = viagemparada.viagem_id "
                + "WHERE PASSAGEIRO_VIAGEM.PASSAGEIRO_ID =:ID "
                + "ORDER BY PASSAGEIRO_VIAGEM.passageiro_id"
                + "OFFSET :PAGINA LIMIT :LIMITE";
        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("ID", id);
        query.setParameter("LIMITE", limite);
        query.setParameter("PAGINA", paginacao);
        var result = query.list();
        for (var object : result) {
            var tuple = (Object[]) object;
            var nomeMotorista = (String) tuple[0];
            var valor = (Double) tuple[1];
            var data = (Date) tuple[2];
            var viagemId = ((BigInteger) tuple[3]).longValue();

            var viagem = new Viagem();
            viagem.setId(viagemId);

            historico.add(
                    HistoricoDto.builder()
                            .nome_motorista(nomeMotorista)
                            .valor(valor)
                            .data(data)
                            .id_viagem(viagem)
                            .build()
            );
        }
        return historico;
    }

    @Override
    public int quantidadeHistoricoTotal(Long id) {
        String sql = "SELECT COUNT(*) "
                + "FROM PASSAGEIRO_VIAGEM\r\n"
                + "INNER JOIN VIAGEMPARADA ON PASSAGEIRO_VIAGEM.PARADAEMBARQUE_ID = VIAGEMPARADA.ID\r\n"
                + "INNER JOIN VIAGEM ON VIAGEM.ID = VIAGEMPARADA.VIAGEM_ID\r\n"
                + "INNER JOIN MOTORISTA ON MOTORISTA.ID = VIAGEM.MOTORISTA_ID\r\n"
                + "WHERE PASSAGEIRO_VIAGEM.PASSAGEIRO_ID = :ID";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("ID", id);
        var result = query.list();
        for (var object : result) {
            var tuple = object;
            return (((BigInteger) tuple).intValue());

        }
        return 0;
    }

    @Override
    public PassageiroViagem byPassagem(Passagem passagem) {
        var criteria = getCurrentSession().createCriteria(PassageiroViagem.class);
        criteria.createAlias("passagem", "passagem");
        criteria.add(Restrictions.eq("passagem.id", passagem.getId()));
        criteria.setMaxResults(1);
        criteria.addOrder(Order.desc("id"));
        return (PassageiroViagem) criteria.uniqueResult();
    }

    @Override
    public PassageiroViagem inicarViagem(PassageiroViagem passageiroViagem) {
        var sql = "INSERT INTO passageiro_viagem (passageiro_id,paradaembarque_id,paradadesembarque_id, valorPassagem) " +
                "VALUES(?,?,?,?) RETURNING id";
        var result = getCurrentSession().createNativeQuery(sql)
                .setParameter(1, passageiroViagem.getPassageiro().getId())
                .setParameter(2, passageiroViagem.getParadaEmbarque().getId())
                .setParameter(3, passageiroViagem.getParadaDesembarque().getId())
                .setParameter(4, passageiroViagem.getValorPassagem())
                .getResultList();
        passageiroViagem.setId(((BigInteger) result.get(0)).longValue());
        return passageiroViagem;
    }

    @Override
    public List<HistoricoPassageiroDto> listHistoricoViagem(int limite, int pagina, int id_passageiro) {
        List<HistoricoPassageiroDto> historico = new ArrayList<>();
        if (pagina == 1) {
            pagina = 0;
        } else {
            pagina = pagina - 1;
            pagina = (pagina * 10) + 1;
        }
        String sql = "SELECT (select VIAGEMPARADA.parada_id from PASSAGEIRO_VIAGEM inner join VIAGEMPARADA ON DADOS_PASSAGEIRO.PARADAEMBARQUE_id = VIAGEMPARADA.ID limit 1) as embarque,\r\n"
                + "	(select VIAGEMPARADA.parada_id from PASSAGEIRO_VIAGEM inner join VIAGEMPARADA ON DADOS_PASSAGEIRO.PARADADESEMBARQUE_id = VIAGEMPARADA.ID limit 1),\r\n"
                + "	DADOS_PASSAGEIRO.DATEEMBARQUE,\r\n" + "	viagem.id,\r\n" + "	PESSOA.NOME,\r\n"
                + "	VEICULO.ANO,\r\n" + "	VEICULO.MODELO,\r\n" + "	VEICULO.PLACA, documento.caminho \r\n"
                + "FROM\r\n" + "	(SELECT *\r\n" + "		FROM PASSAGEIRO\r\n"
                + "		INNER JOIN PASSAGEIRO_VIAGEM ON PASSAGEIRO_VIAGEM.PASSAGEIRO_ID = PASSAGEIRO.ID\r\n"
                + "		WHERE PASSAGEIRO.ID = :id_passageiro \r\n" + "		LIMIT :limite \r\n"
                + "		OFFSET :pagina ) AS DADOS_PASSAGEIRO\r\n"
                + "INNER JOIN VIAGEMPARADA ON DADOS_PASSAGEIRO.paradaembarque_id = VIAGEMPARADA.ID \r\n"
                + "INNER JOIN PARADA ON VIAGEMPARADA.PARADA_ID = PARADA.ID\r\n"
                + "INNER JOIN VIAGEM ON VIAGEM.ID = VIAGEMPARADA.VIAGEM_ID\r\n"
                + "INNER JOIN MOTORISTA ON MOTORISTA.ID = VIAGEM.MOTORISTA_ID\r\n"
                + "INNER JOIN VEICULO ON VEICULO.ID = MOTORISTA.VEICULO_ID\r\n"
                + "INNER JOIN PESSOA ON PESSOA.ID = MOTORISTA.PESSOA_ID inner join documento ON documento.id = PESSOA.fotoperfil_id ";
        List result = getCurrentSession().createNativeQuery(sql).setParameter("id_passageiro", id_passageiro)
                .setParameter("limite", limite).setParameter("pagina", pagina * 10).getResultList();
        System.out.println(id_passageiro);
        System.out.println(pagina);
        System.out.println(limite);
        System.out.println(result.size());
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            HistoricoPassageiroDto historicoPassageiroDto = new HistoricoPassageiroDto();
            if (tuple[0] != null) {
                historicoPassageiroDto.setId_paradaembarque(((BigInteger) tuple[0]).longValue());
            }
            if (tuple[1] != null) {
                historicoPassageiroDto.setId_paradadesembarque(((BigInteger) tuple[1]).longValue());
            }
            historicoPassageiroDto.setEmbarcado_at((Date) tuple[2]);
            historicoPassageiroDto.setId_viagem(((BigInteger) tuple[3]).longValue());
            historicoPassageiroDto.setNome_motorista((String) tuple[4]);
            historicoPassageiroDto.setAno_veiculo((Integer) tuple[5]);
            historicoPassageiroDto.setModelo_veiculo((String) tuple[6]);
            historicoPassageiroDto.setPlaca_veiculo((String) tuple[7]);
            historicoPassageiroDto.setUrlFoto((String) tuple[8]);

            historico.add(historicoPassageiroDto);

        }
        return historico;
    }

    @Override
    public PassageiroViagem atualDoPassageiro(Long id_passageiro) {
        PassageiroViagem entity = null;

        var sql = "SELECT "
                + " passageiro_viagem.id, passageiro_viagem.passageiro_id, passageiro_viagem.passagem_id, passageiro_viagem.valorPassagem "
                + "FROM passageiro_viagem "
                + "WHERE passageiro_id=? AND cancelou IS FALSE AND desembarcou IS FALSE";
        var result = getCurrentSession().createNativeQuery(sql)
                .setParameter(1, id_passageiro)
                .getResultList();
        for (var object : result) {
            var tuple = (Object[]) object;
            entity = new PassageiroViagem();
            entity.setId(((BigInteger) tuple[0]).longValue());
            entity.setPassageiro(passageiroBo.load(((BigInteger) tuple[1]).longValue()));
            if (tuple[2] != null) {
                entity.setPassagem(passagemBo.load(((BigInteger) tuple[2]).longValue()));
            }
            entity.setValorPassagem((double) tuple[3]);
        }
        return entity;
    }

    @Override
    public PassageiroViagem atualDoPassageiroEmbarcado(Long id_passageiro, Long id_viagem) {
        PassageiroViagem entity = new PassageiroViagem();
        var sql = "SELECT " +
                " passageiro_viagem.id,passageiro_viagem.passageiro_id,passageiro_viagem.valorPassagem " +
                "FROM passageiro_viagem " +
                "INNER JOIN viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradaembarque_id " +
                "WHERE passageiro_id= ? AND cancelou IS FALSE AND motivonaoembarqueenum IS NULL AND viagemparada.viagem_id=?";
        var result = getCurrentSession()
                .createNativeQuery(sql)
                .setParameter(1, id_passageiro)
                .setParameter(2, id_viagem)
                .getResultList();
        for (var object : result) {
            var tuple = (Object[]) object;
            entity.setId(((BigInteger) tuple[0]).longValue());
            entity.setPassageiro(passageiroBo.load(((BigInteger) tuple[1]).longValue()));
            entity.setValorPassagem(((Double) tuple[2]));
        }
        return entity;
    }

    @Override
    public void passageiroParada(PassageiroViagem entity) {
        var sql = "UPDATE passageiro_viagem SET embarcou = ? ";
        if (entity.isEmbarcou()) {
            sql += ", dateEmbarque = CURRENT_TIMESTAMP ";
        }
        sql += " WHERE id = ?";

        var query = getCurrentSession().createNativeQuery(sql);
        query.setParameter(1, entity.isEmbarcou());
        query.setParameter(2, entity.getId());
        query.executeUpdate();
    }

    @Override
    public PassageiroViagem paradasDoPassageiro(Long id_passageiro, Long id_passageiroviagem) {
        PassageiroViagem passageiroViagem;
        System.out.println("idvvvpapa" + id_passageiroviagem);
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT PASSAGEIRO_VIAGEM.PARADAEMBARQUE_ID,\r\n" + "	PASSAGEIRO_VIAGEM.PARADADESEMBARQUE_ID\r\n"
                + "FROM PASSAGEIRO_VIAGEM\r\n" + "WHERE PASSAGEIRO_VIAGEM.ID = ?\r\n"
                + "	AND PASSAGEIRO_VIAGEM.DATEEMBARQUE IS NOT NULL\r\n"
                + "	AND PASSAGEIRO_VIAGEM.DATEDESEMBARQUE IS NOT NULL");
        System.out.println(sql);
        List result = getCurrentSession().createNativeQuery(sql.toString()).setParameter(1, id_passageiroviagem).list();
        System.out.println(result.size());
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            passageiroViagem = new PassageiroViagem();
            ViagemParada viagemParada = new ViagemParada();
            Parada parada = new Parada();
            System.out.println(((BigInteger) tuple[0]).longValue() + " aaasdas");
            viagemParada = idParadaEmbarque(((BigInteger) tuple[0]).longValue(), id_passageiroviagem);
            passageiroViagem.setParadaEmbarque(viagemParada);
            viagemParada = idParadaDesembarque(((BigInteger) tuple[1]).longValue(), id_passageiroviagem);
            passageiroViagem.setParadaDesembarque(viagemParada);
            System.out.println("auqii");
            System.out.println(passageiroViagem.getParadaEmbarque().getParada().getId());
            return passageiroViagem;
        }
        return null;
    }

    private ViagemParada idParadaEmbarque(Long id, Long id_passageiroviagem) {
        ViagemParada viagemParada = new ViagemParada();
        StringBuilder sql = new StringBuilder();
        sql.append("\r\n" + "	SELECT viagemparada.viagem_id,viagemparada.parada_id\r\n" + "FROM PASSAGEIRO_VIAGEM\r\n"
                + "inner join viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradaembarque_id\r\n"
                + "WHERE PASSAGEIRO_VIAGEM.ID = ?");
        System.out.println(sql);
        List result = getCurrentSession().createNativeQuery(sql.toString()).setParameter(1, id_passageiroviagem).list();
        System.out.println(result.size());
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            Parada parada = new Parada();
            parada.setId(((BigInteger) tuple[1]).longValue());
            viagemParada.setParada(parada);
            Viagem viagem = new Viagem();
            viagem.setId(((BigInteger) tuple[0]).longValue());
            viagemParada.setViagem(viagem);
            return viagemParada;
        }
        return null;
    }

    @Override
    public ViagemParada idParadaDesembarque(Long id, Long id_passageiroviagem) {
        ViagemParada viagemParada = new ViagemParada();
        StringBuilder sql = new StringBuilder();
        sql.append("\r\n" + "	SELECT viagemparada.viagem_id,viagemparada.parada_id\r\n" + "FROM PASSAGEIRO_VIAGEM\r\n"
                + "inner join viagemparada ON viagemparada.id = PASSAGEIRO_VIAGEM.paradadesembarque_id\r\n"
                + "WHERE PASSAGEIRO_VIAGEM.ID = ?");
        List result = getCurrentSession().createNativeQuery(sql.toString()).setParameter(1, id_passageiroviagem).list();
        System.out.println(sql);
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            Parada parada = new Parada();
            parada.setId(((BigInteger) tuple[1]).longValue());
            viagemParada.setParada(parada);
            Viagem viagem = new Viagem();
            viagem.setId(((BigInteger) tuple[0]).longValue());
            viagemParada.setViagem(viagem);
            return viagemParada;
        }
        return null;
    }

    @Override
    public ViagemParada idParadaDesembarqueByViagemParada(Long id, Long id_parada) {
        ViagemParada viagemParada = new ViagemParada();
        StringBuilder sql = new StringBuilder();
        sql.append("select id,viagem_id from viagemparada where viagem_id=? and parada_id=?");
        List result = getCurrentSession().createNativeQuery(sql.toString()).setParameter(1, id)
                .setParameter(2, id_parada).list();
        System.out.println(sql);
        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            Parada parada = new Parada();
            parada.setId(((BigInteger) tuple[1]).longValue());
            viagemParada.setParada(parada);
            Viagem viagem = new Viagem();
            viagem.setId(((BigInteger) tuple[0]).longValue());
            viagemParada.setViagem(viagem);
            return viagemParada;
        }
        return null;
    }

    @Override
    public void cancelarAtual(PassageiroViagem passageiroViagem) {
        if (systemProperties.isDebugMode()) {
            LogUtil.out("UPDATE passageiro_viagem SET cancelou = TRUE WHERE id= ?", getClass());
            LogUtil.out("ID = " + passageiroViagem.getId(), getClass());
        }

        getCurrentSession()
                .createNativeQuery("UPDATE passageiro_viagem SET cancelou = TRUE WHERE id= ?")
                .setParameter(1, passageiroViagem.getId())
                .executeUpdate();
    }

    @Override
    public void finalizarViagem(@NotNull PassageiroViagem passageiroViagem, Long paradaDesembarque) {
        var sql = "UPDATE passageiro_viagem SET " +
                "desembarcou = TRUE, " +
                "datedesembarque = CURRENT_TIMESTAMP, " +
                "paradadesembarque_id = ? " +
                "WHERE id=?";
        getCurrentSession().createNativeQuery(sql)
                .setParameter(1, paradaDesembarque)
                .setParameter(2, passageiroViagem.getId())
                .executeUpdate();
    }

    @Override
    public Object paraTerceiros(PassageiroViagem passageiroViagem) {
        getCurrentSession().createNativeQuery(
                        "UPDATE passageiro_viagem SET " +
                                "embarcou=true, " +
                                "desembarcou=true, " +
                                "dateembarque=to_timestamp(?), " +
                                "datedesembarque=to_timestamp(?), " +
                                "paradadesembarque_id=?, " +
                                "paradaembarque_id=? " +
                                "WHERE id=?;")
                .setParameter(1, new Date().getTime()).setParameter(2, new Date().getTime())
                .setParameter(3, passageiroViagem.getParadaEmbarque().getId())
                .setParameter(4, passageiroViagem.getParadaDesembarque().getId())
                .setParameter(5, passageiroViagem.getId()).executeUpdate();
        return passageiroViagem;
    }

    @Override
    public void atualizarValorPassagem(@NotNull PassageiroViagem passageiroViagem) {
        var sql = "UPDATE passageiro_viagem set valorpassagem = ? where id= ?";
        getCurrentSession()
                .createNativeQuery(sql)
                .setParameter(1, passageiroViagem.getValorPassagem())
                .setParameter(2, passageiroViagem.getId())
                .executeUpdate();
    }

    @Override
    public void guardarPassagem(PassageiroViagem passageiroViagem) {
        var sql = "UPDATE passageiro_viagem set passagem_id =? where id=?";
        getCurrentSession().createNativeQuery(sql)
                .setParameter(1, passageiroViagem.getPassagem().getId())
                .setParameter(2, passageiroViagem.getId())
                .executeUpdate();

    }


    @Override
    public List<ProximoParadaDto> proximoParada(Viagem viagem, double lat, double lng) {
        var list = new ArrayList<ProximoParadaDto>();

        var sql = "SELECT " +
                "    passageiro_viagem.id, passageiro.pushid, " +
                "    veiculo.marca, veiculo.modelo, veiculo.placa, " +
                "    pessoa.nome, " +
                "    (1609.34*(parada.geoposicao <@>CAST( :point AS POINT))) " +
                "FROM viagemparada " +
                "INNER JOIN viagem ON viagem.id = viagemparada.viagem_id " +
                "INNER JOIN parada ON parada.id = viagemparada.parada_id " +
                "INNER JOIN passageiro_viagem ON passageiro_viagem.paradaembarque_id = viagemparada.id " +
                "INNER JOIN passageiro ON passageiro.id = passageiro_viagem.passageiro_id " +
                "INNER JOIN motorista ON motorista.id = viagem.motorista_id " +
                "INNER JOIN veiculo ON veiculo.id = motorista.veiculo_id " +
                "INNER JOIN pessoa ON pessoa.id = motorista.pessoa_id " +
                "WHERE viagemparada.viagem_id = :id " +
                "AND (1609.34*(parada.geoposicao <@>CAST( :point AS POINT))) < 1000 " +
                "AND viagemparada.datemomentopassagem IS NULL " +
                "AND passageiro_viagem.cancelou IS FALSE " +
                "AND passageiro_viagem.embarcou IS FALSE";
        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("point", Coordenada.coordenadaToString(lat, lng));
        query.setParameter("id", viagem.getId());
        var result = query.list();
        for (var object : result) {
            var tuple = (Object[]) object;

            var passageiroViagem = (BigInteger) tuple[0];
            var push = (String) tuple[1];
            var marca = (String) tuple[2];
            var modelo = (String) tuple[3];
            var placa = (String) tuple[4];
            var motorista = (String) tuple[5];
            var distancia = (Double) tuple[6];

            list.add(
                    ProximoParadaDto.builder()
                            .passageiroViagem(passageiroViagem)
                            .push(push)
                            .marca(marca)
                            .modelo(modelo)
                            .placa(placa)
                            .motorista(motorista)
                            .distancia(distancia)
                            .build()
            );
        }
        return list;
    }

    @Override
    public List<ProximoParadaDto> autoDesembarque(@NotNull Viagem viagem) {
        var list = new ArrayList<ProximoParadaDto>();

        var sql = "SELECT " +
                "    passageiro_viagem.id, passageiro.pushid, " +
                "    veiculo.marca, veiculo.modelo, veiculo.placa, " +
                "    pessoa.nome " +
                "FROM viagemparada " +
                "INNER JOIN viagem ON viagem.id = viagemparada.viagem_id " +
                "INNER JOIN parada ON parada.id = viagemparada.parada_id " +
                "INNER JOIN passageiro_viagem ON passageiro_viagem.paradadesembarque_id = viagemparada.id " +
                "INNER JOIN passageiro ON passageiro.id = passageiro_viagem.passageiro_id " +
                "INNER JOIN motorista ON motorista.id = viagem.motorista_id " +
                "INNER JOIN veiculo ON veiculo.id = motorista.veiculo_id " +
                "INNER JOIN pessoa ON pessoa.id = motorista.pessoa_id " +
                "WHERE viagemparada.viagem_id = :id " +
                "AND viagemparada.datemomentopassagem IS NOT NULL AND passageiro_viagem.embarcou = TRUE AND passageiro_viagem.desembarcou = FALSE";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id", viagem.getId());
        var result = query.list();
        for (var object : result) {
            var tuple = (Object[]) object;

            var passageiroViagem = (BigInteger) tuple[0];
            var push = (String) tuple[1];
            var marca = (String) tuple[2];
            var modelo = (String) tuple[3];
            var placa = (String) tuple[4];
            var motorista = (String) tuple[5];

            list.add(
                    ProximoParadaDto.builder()
                            .passageiroViagem(passageiroViagem)
                            .push(push)
                            .marca(marca)
                            .modelo(modelo)
                            .placa(placa)
                            .motorista(motorista)
                            .build()
            );

            var q = getCurrentSession().createSQLQuery("UPDATE passageiro_viagem SET datedesembarque = CURRENT_TIMESTAMP, desembarcou = TRUE WHERE id = :id");
            q.setParameter("id", passageiroViagem);
            q.executeUpdate();
        }
        return list;
    }

    @Override
    public PassageiroViagem minhaViagemAtualPassageiro(long id, @NotNull List<Viagem> viagens) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(PassageiroViagem.class);
        var root = cq.from(PassageiroViagem.class);

        var ids = viagens.stream().map(Viagem::getId).collect(Collectors.toSet());
        cq.where(
                root.join("paradaEmbarque").join("viagem").get("id").in(ids),
                cb.equal(root.join("passageiro").get("id"), id),
                cb.equal(root.get("cancelou"), false)
        );
        cq.orderBy(cb.desc(root.get("id")));
        return getSingleResultOrNull(cq);
    }
}
