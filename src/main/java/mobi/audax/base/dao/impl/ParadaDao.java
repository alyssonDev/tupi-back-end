/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import mobi.audax.base.bean.Parada;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bean.ViagemParada;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.coordenada.Coordenada;
import mobi.audax.base.dao.IParadaDao;
import mobi.audax.base.database.table.TableName;
import mobi.audax.base.dto.motorista.MotoristaViagem;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ParadaDao extends AbstractHibernateDao<Parada> implements IParadaDao {

    public ParadaDao() {
        super(Parada.class);
    }

    @Override
    public List<TempoParadaDto> listViagensAtivasProximas(double latitude, double longitude) {
        var pontos = new ArrayList<TempoParadaDto>();

        var sql = "SELECT " +
                "viagem.id AS viagem_id, " +
                "parada.id AS parada_id, " +
                "parada.nome, " +
                "pessoa.nome AS motorista_nome, " +
                "documento.caminho, " +
                "veiculo.marca, " +
                "veiculo.modelo, " +
                "veiculo.placa, " +
                "(CASE WHEN (CEIL(1609.34*(parada.geoposicao <@> CAST( :coordenada AS POINT)))/1000<=1) THEN CAST(parada.geoposicao AS VARCHAR) ELSE NULL END) AS posicao " +
                "FROM rota " +
                "INNER JOIN viagem ON rota.id = viagem.rota_id " +
                "INNER JOIN viagemparada ON viagemparada.viagem_id= viagem.id " +
                "INNER JOIN parada ON viagemparada.parada_id = parada.id " +
                "INNER JOIN motorista ON motorista.id = viagem.motorista_id " +
                "INNER JOIN pessoa ON pessoa.id = motorista.pessoa_id " +
                "LEFT JOIN documento ON documento.id = pessoa.fotoPerfil_id " +
                "INNER JOIN veiculo ON veiculo.id = motorista.veiculo_id  " +

                "WHERE viagem.concluido = FALSE " +
                "AND viagem.dateconclusao IS NULL " +
                "AND viagemparada.datemomentopassagem IS NULL " +
                "AND (CEIL(1609.34*(parada.geoposicao <@> Cast( :coordenada AS POINT)))/1000<=1) " +
                "AND viagem.concluido IS false AND parada.id = ANY(array[(select (SELECT ARRAY (  SELECT UNNEST(ARRAY_AGG((PARADA.id)))as id order by id asc LIMIT (   SELECT array_upper(ARRAY_AGG((PARADA.id)), 1) - 1))) as arq  from parada inner join rota_parada on ROTA_PARADA.PARADA_ID = PARADA.ID      where rota.id=ROTA_PARADA.rota_id  group by rota_id limit 1)]) " +

                "GROUP BY viagem.id, parada.id, pessoa.nome, documento.caminho, veiculo.marca, veiculo.modelo, veiculo.placa";


        var result = getCurrentSession().createSQLQuery(sql).setParameter("coordenada", Coordenada.coordenadaToString(latitude, longitude)).list();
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
                    .embarque(parada)
                    .build();

            pontos.add(tempoParada);
        }
        return pontos;
    }

    @Override
    public List<CoordenadaDto> posicaoAtualAteCoordenada(Long id_viagem, Long id_parada) {
        var list = new ArrayList<CoordenadaDto>();

        var sql = "SELECT " +
                "parada.ID, " +
                "CAST(parada.GEOPOSICAO AS VARCHAR), " +
                "CAST(viagem.geomovimentacao[array_upper(viagem.geomovimentacao, 1)] AS VARCHAR) " +
                "FROM viagem " +
                "LEFT JOIN rota ON rota.id = viagem.rota_id " +
                "INNER JOIN rota_parada ON rota_parada.ROTA_ID=rota.id " +
                "INNER JOIN parada ON rota_parada.PARADA_ID=parada.id " +
                "INNER JOIN viagemparada ON parada.id=viagemparada.parada_id " +
                "WHERE viagem.ID= :id_viagem AND viagemparada.datemomentopassagem IS NULL AND parada.id = :id_parada AND Viagem.concluido = FALSE " +
                "LIMIT 1";

        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id_viagem", id_viagem);
        query.setParameter("id_parada", id_parada);
        var result = query.list();

        System.out.println("viagem: " + id_viagem);
        System.out.println("parada: " + id_parada);

        if (!result.isEmpty()) {
            var coordenadaDto = Coordenada.stringToCoordenadaDto((String) ((Object[]) result.get(0))[2]);
            list.add(coordenadaDto);

            for (var object : result) {
                var tuple = (Object[]) object;
                coordenadaDto = Coordenada.stringToCoordenadaDto((String) tuple[1]);
                list.add(coordenadaDto);
            }
        }
        return list;
    }

    @Override
    public List<CoordenadaDto> paradaAteDestinoNaViagem(Long id_viagem, Long id_parada, Long id_destino) {
        var coordenadaDtos = new ArrayList<CoordenadaDto>();

        var sql = new StringBuilder();
        sql.append("SELECT ");
        sql.append(TableName.getJPANameTable(Parada.class) + ".ID, ");
        sql.append("CAST(").append(TableName.getJPANameTable(Parada.class)).append(".GEOPOSICAO AS varchar) ");

        sql.append("FROM ").append(TableName.getJPANameTable(Viagem.class) + " ");

        sql.append("LEFT JOIN ").append(TableName.getJPANameTable(Rota.class));
        sql.append(" ON ");
        sql.append(TableName.getJPANameTable(Rota.class) + ".id=").append(TableName.getJPANameTable(Viagem.class) + ".rota_id ");

        sql.append("INNER JOIN ").append(TableName.getJPAInnerJoinName(Rota.class, Parada.class));
        sql.append(" ON ");
        sql.append(TableName.getJPAInnerJoinName(Rota.class, Parada.class) + ".ROTA_ID=")
                .append(TableName.getJPANameTable(Rota.class) + ".id ");

        sql.append("INNER JOIN ").append(TableName.getJPANameTable(Parada.class));
        sql.append(" ON ");
        sql.append(TableName.getJPAInnerJoinName(Rota.class, Parada.class) + ".PARADA_ID=")
                .append(TableName.getJPANameTable(Parada.class) + ".id ");

        sql.append("INNER JOIN ").append(TableName.getJPANameTable(ViagemParada.class));
        sql.append(" ON ");
        sql.append(TableName.getJPANameTable(Parada.class) + ".id=")
                .append(TableName.getJPANameTable(ViagemParada.class) + ".parada_id ");

        sql.append("WHERE " + TableName.getJPANameTable(Viagem.class) + ".ID= :id_viagem ");
        sql.append("AND ").append(TableName.getJPANameTable(ViagemParada.class) + ".datemomentopassagem is NULL ");
        sql.append("AND (").append(TableName.getJPANameTable(Parada.class) + ".id >= :id_parada ");
        sql.append("AND ").append(TableName.getJPANameTable(Parada.class) + ".id <= :id_destino) ");

        sql.append(" GROUP BY parada.ID, CAST(parada.GEOPOSICAO AS varchar) ")
                .append(" ORDER BY parada.ID ASC ");

        System.out.println("PARADA ORIGEM " + id_parada);
        System.out.println("PARADA DESTINO " + id_destino);

        List result = getCurrentSession().createSQLQuery(sql.toString()).setParameter("id_viagem", id_viagem)
                .setParameter("id_parada", id_parada).setParameter("id_destino", id_destino).list();

        for (Object object : result) {
            Object[] tuple = (Object[]) object;
            CoordenadaDto coordenadaDto = Coordenada.stringToCoordenadaDto((String) tuple[1]);
            coordenadaDtos.add(coordenadaDto);
        }

        return coordenadaDtos;
    }

    @Override
    public void removerDaRota(Long id) {
        getCurrentSession().createNativeQuery("DELETE FROM rota_parada WHERE parada_id=?").setParameter(1, id).executeUpdate();
    }

    @Override
    public void insertOrUpdate(@NotNull Parada entity) {

        var isUpdate = false;
        if (entity.getId() != null) {
            if (super.load(entity.getId()) != null) {
                isUpdate = true;
            }
        }

        var sql = !isUpdate ?
                "INSERT INTO parada (nome, geoposicao) VALUES (?, POINT(?)) RETURNING ID"
                :
                "UPDATE parada SET nome = ?, geoposicao = POINT(?) WHERE id = ?";


        var query = getCurrentSession().createNativeQuery(sql);
        query.setParameter(1, entity.getNome());
        query.setParameter(2, Coordenada.pointToStr(entity.getGeoPosicao()));
        if (isUpdate) {
            query.setParameter(3, entity.getId());
            query.executeUpdate();
        } else {
            var result = query.list();
            entity.setId(((BigInteger) result.get(0)).longValue());
        }
    }

}
