/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Parada;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.coordenada.Coordenada;
import mobi.audax.base.dao.IPassagemDao;
import mobi.audax.base.dao.IViagemDao;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.dto.ViagemFinanceiro;
import mobi.audax.base.dto.motorista.MotoristaViagem;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.ParameterMode;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

@Repository
public class ViagemDao extends AbstractHibernateDao<Viagem> implements IViagemDao {

    @Autowired
    private IPassagemDao iPassagemDao;

    public ViagemDao() {
        super(Viagem.class);
    }

    @Override
    public int viagensDoMotorista(Long id) {
        return getCurrentSession().doReturningWork((cnctn) -> {
            var count = 0;
            var sql = "SELECT COUNT(id) AS regs FROM viagem WHERE motorista_id = ?";
            try (var prepSt = cnctn.prepareStatement(sql)) {
                prepSt.setLong(1, id);
                try (var result = prepSt.executeQuery()) {
                    while (result.next()) {
                        count = result.getInt("regs");
                    }
                }
            }
            return count;
        });
    }

    @Override
    public Motorista motoristaAtivaByMotorista(Long id) {

        String sql = "SELECT " +
                "MOTORISTA.* " +
                "FROM " +
                Viagem.class.getSimpleName() + " " +
                "INNER JOIN " + Motorista.class.getSimpleName() + " ON " +
                Viagem.class.getSimpleName() + "." + Motorista.class.getSimpleName() + "_id" +
                "=" +
                Motorista.class.getSimpleName() + ".id " +
                "WHERE " +
                Motorista.class.getSimpleName() + ".id =:id " +
                "AND " +
                Viagem.class.getSimpleName() + ".dateinicio IS NOT NULL " +
                "AND " +
                Viagem.class.getSimpleName() + ".concluido IS false LIMIT 1";

        return getCurrentSession()
                .createNativeQuery(sql, Motorista.class)
                .setParameter("id", id).uniqueResult();
    }

    @Override
    public Viagem ativaByMotorista(Long id) {
        String sql = "SELECT " +
                Viagem.class.getSimpleName() + ".* " +
                "FROM " +
                Viagem.class.getSimpleName() + " " +
                "INNER JOIN " + Motorista.class.getSimpleName() + " ON " +
                Viagem.class.getSimpleName() + "." + Motorista.class.getSimpleName() + "_id" +
                "=" +
                Motorista.class.getSimpleName() + ".id " +
                "WHERE " +
                Motorista.class.getSimpleName() + ".id =:id " +
                "AND " +
                Viagem.class.getSimpleName() + ".dateinicio IS NOT NULL " +
                "AND " +
                Viagem.class.getSimpleName() + ".concluido IS false";

        return ((Viagem) getCurrentSession().createNativeQuery(sql).setParameter("id", id).uniqueResult());
    }

    @Override
    public void persistMovimentacao(Viagem viagem, double x, double y) {
        var posicao = "(" + x + "," + y + ")";
        var query = getCurrentSession()
                .createStoredProcedureQuery("INSERT_OR_UPDATE_MOVIMENTACAO_VIAGEM")
                .registerStoredProcedureParameter(1, String.class, ParameterMode.IN)
                .registerStoredProcedureParameter(2, Long.class, ParameterMode.IN).setParameter(1, posicao)
                .setParameter(2, viagem.getId());
        query.getResultList();
    }

    @Override
    public Viagem persistViagem(Viagem viagem) {
        String sql = "INSERT INTO " +
                Viagem.class.getSimpleName() +
                "( " +
                "dateinicio,motorista_id, rota_id " +
                ") " +
                "VALUES " +
                "( " +
                ":datainicio ,:motorista_id , :rota_id " +
                ") RETURNING id";
        List result = getCurrentSession().createNativeQuery(sql)
                .setParameter("datainicio", viagem.getDateInicio())
                .setParameter("motorista_id", viagem.getMotorista().getId())
                .setParameter("rota_id", viagem.getRota().getId()).list();
        viagem.setId(Long.valueOf(String.valueOf(result.get(0))));
        return viagem;
    }

    @Override
    public void updateViagem(Viagem viagem) {
        var sql = "UPDATE viagem SET "
                + "concluido = :concluido, "
                + "dateconclusao = CURRENT_TIMESTAMP, "
                + "concluidoantesdestino = :concluidoantesdestino "
                + "WHERE id = :id";

        getCurrentSession().createNativeQuery(sql)
                .setParameter("concluido", viagem.isConcluido())
                .setParameter("concluidoantesdestino", viagem.isConcluidoAntesDestino())
                .setParameter("id", viagem.getId())
                .executeUpdate();
    }

    /**
     * Query:
     * <p>
     * SELECT viagem.id FROM viagem INNER JOIN rota ON viagem.ROTA_ID=rota.ID LEFT
     * JOIN rota_parada ON rota_parada.ROTA_ID=rota.ID LEFT JOIN parada ON
     * rota_parada.PARADA_ID=parada.ID WHERE ((rota.geofim <@>CAST( ? AS
     * POINT))/1000<=3) OR ((parada.GEOPOSICAO <@>CAST( ? AS POINT))/1000<=3)
     */
    @Override
    public List<TempoParadaDto> comDestinoProximos(Double latitude, Double longitude) {
        var viagens = new ArrayList<TempoParadaDto>();

        var sql = "SELECT " +
                "viagem.id, " +
                "parada.id AS id_parada, " +
                "parada.nome, " +
                "pessoa.nome AS motorista_nome, " +
                "documento.caminho, " +
                "veiculo.marca, " +
                "veiculo.modelo, " +
                "veiculo.placa, " +
                "(CASE WHEN (CEIL(1609.34*(parada.geoposicao <@> CAST( :coordenada AS POINT)))/1000<=1) THEN CAST(parada.geoposicao AS VARCHAR) ELSE NULL END) " +
                "FROM rota " +
                "INNER JOIN viagem ON rota.id = viagem.rota_id " +
                "INNER JOIN viagemparada ON viagemparada.viagem_id= viagem.id " +
                "INNER JOIN parada ON viagemparada.parada_id = parada.id " +
                "INNER JOIN motorista ON motorista.id = viagem.motorista_id " +
                "INNER JOIN pessoa ON pessoa.id = motorista.pessoa_id " +
                "LEFT JOIN documento ON documento.id = pessoa.fotoPerfil_id " +
                "INNER JOIN veiculo ON veiculo.id = motorista.veiculo_id " +

                "WHERE viagem.concluido = FALSE " +
                "AND viagem.dateconclusao IS NULL " +
                "AND viagemparada.datemomentopassagem IS NULL " +
                "AND (CEIL(1609.34*(parada.geoposicao <@>CAST( :coordenada AS POINT)))/1000<=1) " +
                "AND parada.id = ANY(array[(select (SELECT ARRAY ( SELECT UNNEST(ARRAY_AGG((PARADA.id)))as id order by id desc LIMIT (  SELECT array_upper(ARRAY_AGG((PARADA.id)), 1) - 1))) as arq from parada inner join rota_parada on ROTA_PARADA.PARADA_ID = PARADA.ID where rota.id=ROTA_PARADA.rota_id group by rota_id limit 1)]) " +

                "GROUP BY viagem.id, parada.id, pessoa.nome, documento.caminho, veiculo.marca, veiculo.modelo, veiculo.placa";

        var result = getCurrentSession().createNativeQuery(sql).setParameter("coordenada", Coordenada.coordenadaToString(latitude, longitude)).list();

        for (var object : result) {
            var tuple = (Object[]) object;
            var tupleindex = 0;

            var viagemId = ((BigInteger) tuple[tupleindex++]).longValue();
            var paradaId = ((BigInteger) tuple[tupleindex++]).longValue();
            var paradaNome = (String) tuple[tupleindex++];
            var motoristaNome = (String) tuple[tupleindex++];
            var motoristaFoto = (String) tuple[tupleindex++];
            var veiculoMarca = (String) tuple[tupleindex++];
            var veiculoModelo = (String) tuple[tupleindex++];
            var veiculoPlaca = (String) tuple[tupleindex++];
            var coordenada = Coordenada.stringToCoordenadaDto((String) tuple[tupleindex++]);

            var parada = ParadaDto.builder()
                    .id(paradaId)
                    .nome(paradaNome)
                    .build();
            parada.setLatitude(coordenada.getLatitude());
            parada.setLongitude(coordenada.getLongitude());


            var tempoParada = TempoParadaDto.builder()
                    .viagem(viagemId)
                    .motoristaViagem(
                            MotoristaViagem.builder()
                                    .marca(veiculoMarca)
                                    .modelo(veiculoModelo)
                                    .placa(veiculoPlaca)
                                    .motorista(motoristaNome)
                                    .foto(motoristaFoto)
                                    .build()
                    )
                    .destino(parada)
                    .build();

            viagens.add(tempoParada);
        }

        return viagens;
    }

    @Override
    public Rota carregarRotaPorViagem(Long id_viagem) {
        var sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append("ROTA.ID, ");
        sql.append("ARRAY_TO_STRING(ARRAY_AGG((PARADA.GEOPOSICAO)),'/') ");
        sql.append("FROM ROTA ");
        sql.append("LEFT JOIN ROTA_PARADA ON ROTA_PARADA.ROTA_ID = ROTA.ID ");
        sql.append("LEFT JOIN PARADA ON PARADA.ID = ROTA_PARADA.PARADA_ID ");
        sql.append("INNER JOIN VIAGEM ON VIAGEM.ROTA_ID = ROTA.ID ");
        sql.append("WHERE VIAGEM.ID = :id ");
        sql.append("GROUP BY ROTA.ID ");

        System.out.println("SQL " + sql);

        var query = getCurrentSession().createSQLQuery(sql.toString());
        query.setParameter("id", id_viagem);
        var result = query.list();

        for (var object : result) {
            var tuple = (Object[]) object;

            var paradasStr = ((String) tuple[1]).split("/");

            var paradas = new ArrayList<Parada>();
            Arrays.asList(paradasStr).forEach(paradaStr -> {
                if (paradaStr.length() > 0) {
                    var parada = new Parada();
                    parada.setGeoPosicao(Coordenada.coordinateToPointer(paradaStr));
                    paradas.add(parada);
                }
            });

            var rota = new Rota();
            rota.setParadas(paradas);
            rota.setId(((BigInteger) tuple[0]).longValue());
            rota.setGeoInicio(rota.getParadas().size() < 1 ? null : rota.getParadas().get(0).getGeoPosicao());
            rota.setGeoFim(rota.getParadas().size() < 1 ? null : rota.getParadas().get(rota.getParadas().size() - 1).getGeoPosicao());

            System.out.println("Rota ==> " + rota.getId());

            return rota;
        }

        return null;
    }

    @Override
    public CoordenadaDto ultimaPosicaoViagem(Long id_viagem) {
        String sql = "SELECT CAST(geomovimentacao[array_upper(geomovimentacao, 1)]AS VARCHAR) " +
                "FROM viagem " +
                "WHERE id = :id_viagem ";
        var result = getCurrentSession().createSQLQuery(sql)
                .setParameter("id_viagem", id_viagem)
                .list();
        for (var object : result) {
            return Coordenada.stringToCoordenadaDto((String) object);
        }
        return null;
    }

    /*
     * Query:
     *
     * SELECT ROTA.ID, CAST(ROTA.GEOFIM AS varchar), CAST(ROTA.GEOINCIO AS varchar),
     * ARRAY_TO_STRING(ARRAY_AGG((PARADA.GEOPOSICAO)),'/') FROM ROTA LEFT JOIN
     * ROTA_PARADA ON ROTA_PARADA.ROTA_ID = ROTA.ID LEFT JOIN PARADA ON PARADA.ID =
     * ROTA_PARADA.PARADA_ID INNER JOIN VIAGEM ON VIAGEM.ROTA_ID = ROTA.ID WHERE
     * VIAGEM.ID = 37 AND VIAGEM.concluido IS NOT TRUE AND PARADA.id between 1 and 2
     * GROUP BY ROTA.ID
     *
     *
     */
    @Override
    public Rota carregarRotaPorViagemEntreParadas(Long id_viagem, Long id_paradainicio, Long id_paradainicio2) {
        String sql = "SELECT " +
                "ROTA.ID, " +
                "ARRAY_TO_STRING(ARRAY_AGG((PARADA.GEOPOSICAO)),'/') " +
                "FROM ROTA " +
                "LEFT JOIN ROTA_PARADA ON ROTA_PARADA.ROTA_ID = ROTA.ID " +
                "LEFT JOIN PARADA ON PARADA.ID = ROTA_PARADA.PARADA_ID " +
                "INNER JOIN VIAGEM ON VIAGEM.ROTA_ID = ROTA.ID " +
                "WHERE VIAGEM.ID = :id AND VIAGEM.concluido IS NOT TRUE AND PARADA.id between :parada1 and :parada2 " +
                "GROUP BY ROTA.ID ";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id", id_viagem);
        query.setParameter("parada1", id_paradainicio);
        query.setParameter("parada2", id_paradainicio2);
        var result = query.list();

        for (var object : result) {
            var tuple = (Object[]) object;

            var paradasStr = ((String) tuple[1]).split("/");

            var paradas = new ArrayList<Parada>();
            Arrays.asList(paradasStr).forEach(paradaStr -> {
                if (paradaStr.length() > 0) {
                    var parada = new Parada();
                    parada.setGeoPosicao(Coordenada.coordinateToPointer(paradaStr));

                    paradas.add(parada);
                }
            });

            var rota = new Rota();
            rota.setParadas(paradas);
            rota.setId(((BigInteger) tuple[0]).longValue());
            rota.setGeoInicio(rota.getParadas().get(0).getGeoPosicao());
            rota.setGeoFim(rota.getParadas().get(rota.getParadas().size() - 1).getGeoPosicao());

            return rota;
        }

        return null;
    }

    @Override
    public Rota carregarRotaPorViagemEntreParadasChegados(Long id_viagem, Long id_paradainicio, Long id_paradainicio2) {
        String sql = "SELECT " +
                "ROTA.ID, " +
                "ARRAY_TO_STRING(ARRAY_AGG((PARADA.GEOPOSICAO)),'/'), " +
                "ROTA.inicio,ROTA.fim " +
                "FROM ROTA " +
                "LEFT JOIN ROTA_PARADA ON ROTA_PARADA.ROTA_ID = ROTA.ID " +
                "LEFT JOIN PARADA ON PARADA.ID = ROTA_PARADA.PARADA_ID " +
                "INNER JOIN VIAGEM ON VIAGEM.ROTA_ID = ROTA.ID " +
                "WHERE VIAGEM.ID = :id AND VIAGEM.concluido IS TRUE AND PARADA.id between :parada1 and :parada2 " +
                "GROUP BY ROTA.ID ";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id", id_viagem);
        query.setParameter("parada1", id_paradainicio);
        query.setParameter("parada2", id_paradainicio2);
        var result = query.list();

        for (var object : result) {
            var tuple = (Object[]) object;

            var paradasStr = ((String) tuple[1]).split("/");

            var paradas = new ArrayList<Parada>();
            Arrays.asList(paradasStr).forEach(paradaStr -> {
                if (paradaStr.length() > 0) {
                    Parada parada = new Parada();
                    parada.setGeoPosicao(Coordenada.coordinateToPointer(paradaStr));

                    paradas.add(parada);
                }
            });

            var rota = new Rota();

            rota.setParadas(paradas);

            rota.setId(((BigInteger) tuple[0]).longValue());
            rota.setGeoInicio(rota.getParadas().get(0).getGeoPosicao());
            rota.setGeoFim(rota.getParadas().get(rota.getParadas().size() - 1).getGeoPosicao());
            rota.setInicio((String) tuple[2]);
            rota.setFim((String) tuple[3]);

            return rota;
        }

        return null;
    }

    @Override
    public Viagem viagemAtualDoMotorsita(Long id) {
        var sql = "FROM Viagem WHERE motorista.id= :id AND concluido = FALSE";
        var result = getCurrentSession().createQuery(sql, Viagem.class).setParameter("id", id).list();
        for (var object : result) {
            return object;
        }
        return null;
    }

    @Override
    public Long motoristaDaViagem(Long id) {
        var sql = "SELECT motorista_id FROM viagem WHERE id=:id";
        return ((BigInteger) getCurrentSession().createNativeQuery(sql).setParameter("id", id).uniqueResult()).longValue();
    }

    @Override
    public Rota paradasPassadasPorViagem(Long id_viagem) {
        String sql = "SELECT " +
                "ROTA.ID, " +
                "ARRAY_TO_STRING(ARRAY_AGG((PARADA.GEOPOSICAO)),'/') " +
                "FROM ROTA " +
                "LEFT JOIN ROTA_PARADA ON ROTA_PARADA.ROTA_ID = ROTA.ID " +
                "LEFT JOIN PARADA ON PARADA.ID = ROTA_PARADA.PARADA_ID " +
                "INNER JOIN VIAGEM ON VIAGEM.ROTA_ID = ROTA.ID " +
                "WHERE VIAGEM.ID = :id " +
                "GROUP BY ROTA.ID ";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id", id_viagem);
        var result = query.list();

        for (var object : result) {
            var tuple = (Object[]) object;

            var paradasStr = ((String) tuple[1]).split("/");

            var paradas = new ArrayList<Parada>();
            Arrays.asList(paradasStr).forEach(paradaStr -> {
                if (paradaStr.length() > 0) {
                    var parada = new Parada();
                    parada.setGeoPosicao(Coordenada.coordinateToPointer(paradaStr));

                    paradas.add(parada);
                }
            });

            var rota = new Rota();
            rota.setParadas(paradas);
            rota.setId(((BigInteger) tuple[0]).longValue());
            rota.setGeoInicio(rota.getParadas().size() < 1 ? null : rota.getParadas().get(0).getGeoPosicao());
            rota.setGeoFim(rota.getParadas().size() < 1 ? null : rota.getParadas().get(rota.getParadas().size() - 1).getGeoPosicao());

            return rota;
        }

        return null;
    }

    @Override
    public int countFinalizadas() {
        var sql = "SELECT COUNT(*) FROM VIAGEM WHERE DATECONCLUSAO IS NOT NULL";
        return ((BigInteger) getCurrentSession().createNativeQuery(sql).uniqueResult()).intValue();
    }

    @Override
    public int qtdViagensComRota(Long id_rota) {
        var sql = "SELECT COUNT(*) FROM viagem WHERE rota_id = ?";
        return ((BigInteger) getCurrentSession().createNativeQuery(sql).setParameter(1, id_rota).uniqueResult()).intValue();
    }

    @Override
    public List<PassageiroViagemDto> passageirosViagem(Long id_viagem) {
        var entitys = new ArrayList<PassageiroViagemDto>();
        String sql = "select passageiro_viagem.id  from viagem "
                + "inner join viagemparada ON viagemparada.viagem_id = viagem.id "
                + "inner join passageiro_viagem ON passageiro_viagem.paradaembarque_id = viagemparada.id "
                + "where cancelou is false and  passageiro_viagem.datedesembarque is null and "
                + "passageiro_viagem.dateembarque is not null and viagemparada.viagem_id=?";

        var result = getCurrentSession().createSQLQuery(sql).setParameter(1, id_viagem).list();

        for (var object : result) {
            var entity = new PassageiroViagemDto();
            entity.setId(((BigInteger) object).longValue());
            entitys.add(entity);
        }

        return entitys;
    }

    @Override
    public List<PassageiroViagemDto> passageirosNaoEmbarcados(Long id_viagem) {
        var entitys = new ArrayList<PassageiroViagemDto>();
        var sql = "SELECT passageiro_viagem.id "
                + "FROM viagem "
                + "INNER JOIN viagemparada ON viagemparada.viagem_id = viagem.id "
                + "INNER JOIN passageiro_viagem ON passageiro_viagem.paradaembarque_id = viagemparada.id "
                + "WHERE cancelou IS FALSE AND passageiro_viagem.dateembarque IS NULL AND viagemparada.viagem_id=?";

        var result = getCurrentSession().createSQLQuery(sql).setParameter(1, id_viagem).list();
        for (var object : result) {
            var entity = new PassageiroViagemDto();
            entity.setId(((BigInteger) object).longValue());
            entitys.add(entity);
        }

        return entitys;
    }

    @Override
    public CoordenadaDto posicaoAtualMotorista(Long viagem_id) {

        var sql = "SELECT CAST(GEOMOVIMENTACAO[ARRAY_UPPER(GEOMOVIMENTACAO,1)] AS varchar) FROM VIAGEM WHERE ID = ?";

        var result = getCurrentSession().createSQLQuery(sql).setParameter(1, viagem_id).list();
        for (var object : result) {
            var point = Coordenada.coordinateToPointer((String) object);

            var coordenadaDto = new CoordenadaDto();
            coordenadaDto.setLatitude(point.getCoordinate().getX());
            coordenadaDto.setLongitude(point.getCoordinate().getY());
            return coordenadaDto;
        }

        return null;
    }

    @Override
    public void forceFinalizarViagem(Long id_viagem) {
        var sql = "UPDATE viagem SET "
                + "concluido= true, "
                + "dateconclusao = CURRENT_TIMESTAMP "
                + "WHERE id = ?";
        getCurrentSession()
                .createNativeQuery(sql)
                .setParameter(1, id_viagem)
                .executeUpdate();

    }

    @Override
    public List<PassageiroViagemDto> passageiros(Long viagem) {
        return getCurrentSession().doReturningWork((cnctn) -> {
            var list = new ArrayList<PassageiroViagemDto>();
            var sql = "SELECT * FROM vw_passagers_in_trip WHERE viagem_id = ?";
            System.out.println("SQL: " + sql);
            try (var prepSt = cnctn.prepareStatement(sql)) {
                prepSt.setLong(1, viagem);
                try (var rs = prepSt.executeQuery()) {
                    while (rs.next()) {
                        var entity = new PassageiroViagemDto();
                        entity.setId(rs.getLong("id"));
                        entity.setNome(rs.getString("nome"));
                        entity.setCpf(rs.getLong("cpf"));
                        entity.setEmbarcou(rs.getBoolean("embarcou"));
                        entity.setDesembarcou(rs.getBoolean("desembarcou"));
                        entity.setPush(rs.getString("pushid"));
                        entity.setParaMim(rs.getBoolean("paramim"));
                        entity.setParadaEmbarque(
                                ParadaDto.builder()
                                        .id(rs.getLong("parada_embarque_id"))
                                        .nome(rs.getString("parada_embarque"))
                                .build()
                        );
                        entity.setParadaDesembarque(
                                ParadaDto.builder()
                                        .id(rs.getLong("parada_desembarque_id"))
                                        .nome(rs.getString("parada_desembarque"))
                                .build()
                        );
                        list.add(entity);
                    }
                }
            }

            return list;
        });
    }

    @Override
    public List<Viagem> concluidasMotorista(Motorista motorista, Date inicio, Date fim) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Viagem.class);
        var root = cq.from(Viagem.class);

        super.startPredicate();
        if (motorista != null && motorista.getId() != null) {
            super.addPredicate(cb.equal(root.join("motorista").get("id"), motorista.getId()));
        }
        super.addPredicate(cb.between(cb.function("DATE", Date.class, root.get("dateInicio")), inicio, fim));
        super.addPredicate(cb.equal(root.get("concluido"), true));

        cq.where(super.getPredicates());
        cq.orderBy(cb.asc(root.get("dateInicio")));
        return getResultList(cq, (object) -> {
            if (object != null) {
                this.bidingViagemFinancialInfo((List<Viagem>) object);
            }
        });
    }

    /**
     * Função apenas completa com valores financeiro de cada viagem bem como quantidade de passagens, valores e estornos.
     *
     * @param list List<Viagem>
     */
    private void bidingViagemFinancialInfo(List<Viagem> list) {
        if (list != null && !list.isEmpty()) {
            list.forEach(entity -> {
                var financial = getCurrentSession().doReturningWork((cnctn) -> {
                    var sql = "SELECT "
                            + " COUNT(*) AS passagens,"
                            + " COALESCE(SUM(passagem.valor), 0.0) AS valor, "
                            + " COALESCE(SUM(passagem.estorno), 0.0) AS estorno, "
                            + " ARRAY_AGG(DISTINCT passagem.id) AS ids "
                            + "FROM passageiro_viagem "
                            + "INNER JOIN passagem ON passagem.id = passageiro_viagem.passagem_id "
                            + "WHERE paradaembarque_id IN (SELECT id FROM viagemparada WHERE viagem_id = ?) AND passageiro_viagem.cancelou IS FALSE AND passagem.pago IS TRUE";

                    LogUtil.out(sql.replace("?", String.valueOf(entity.getId())), getClass());
                    ViagemFinanceiro finance = null;
                    try (var ps = cnctn.prepareStatement(sql)) {
                        ps.setLong(1, entity.getId());
                        try (var rs = ps.executeQuery()) {
                            while (rs.next()) {
                                finance = new ViagemFinanceiro();
                                finance.setPassagens(rs.getInt("passagens"));
                                finance.setValor(rs.getBigDecimal("valor"));
                                finance.setEstorno(rs.getBigDecimal("estorno"));

                                if (rs.getArray("ids") != null) {
                                    var array = (Long[]) rs.getArray("ids").getArray();
                                    finance.setPassagems(this.iPassagemDao.byIds(Arrays.asList(array)));
                                }
                            }
                        }
                    }
                    return finance;
                });

                entity.setFinanceiro(financial);
            });
        }
    }

    @Override
    public List<Viagem> ativas() {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Viagem.class);
        var root = cq.from(Viagem.class);
        cq.where(cb.equal(root.get("concluido"), false));
        return getResultList(cq);
    }
}
