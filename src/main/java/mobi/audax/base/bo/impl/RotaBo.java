/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bo.IParadaBo;
import mobi.audax.base.bo.IRotaBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IRotaDao;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.PosicaoViagemDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.ParadaFaltanteException;
import mobi.audax.base.api.heres.HeresMapsRequest;
import mobi.audax.base.api.heres.HeresMapsUtil;
import mobi.audax.base.util.Consulta;

import javax.transaction.Transactional;

@Service
public class RotaBo extends AbstractService<Rota> implements IRotaBo {

    @Autowired
    private IRotaDao dao;
    @Autowired
    private IParadaBo paradaBo;
    @Autowired
    private IViagemBo viagemBo;

    @Transactional(rollbackOn = Exception.class)
    @Override
    public Rota persist(@NotNull Rota entity) {
        entity.getParadas().forEach(parada -> paradaBo.insertOrUpdate(parada));
        entity.setInicio(entity.getParadas().get(0).getNome());
        entity.setFim(entity.getParadas().get(entity.getParadas().size() - 1).getNome());
        return dao.inserirOrUpdate(entity);
    }

    @Override
    public Rota load(Long id) {
        var entity = super.load(id);
        if (entity != null) {
            entity.getParadas().size();
        }
        return entity;
    }

    @Override
    protected IOperations<Rota> getDao() {
        return dao;
    }

    @Override
    public Set<Rota> listTodas() {
        return dao.listTodas();
    }

    @Override
    public List<RotaDto> gerarRotasDto(Set<Rota> listTodas) {
        var rotas = new ArrayList<RotaDto>();
        if (listTodas != null) {
            listTodas.forEach(rota -> rotas.add(gerarRotaDto(rota)));
        }
        return rotas;
    }

    @Override
    public RotaDto gerarRotaDto(@NotNull Rota rota) {
        var rotaDto = new RotaDto();
        rotaDto.setId(rota.getId());
        rotaDto.setDistancia(rota.getDistancia());
        rotaDto.setInicio(rota.getInicio());
        rotaDto.setFim(rota.getFim());
        rotaDto.setNome(rota.getNome());

        var coordenadaDto = new CoordenadaDto();
        coordenadaDto.setLatitude(rota.getGeoInicio() != null ? rota.getGeoInicio().getX() : null);
        coordenadaDto.setLongitude(rota.getGeoInicio() != null ? rota.getGeoInicio().getY() : null);
        rotaDto.setPartida(coordenadaDto);

        coordenadaDto = new CoordenadaDto();
        coordenadaDto.setLatitude(rota.getGeoFim() != null ? rota.getGeoFim().getX() : null);
        coordenadaDto.setLongitude(rota.getGeoFim() != null ? rota.getGeoFim().getY() : null);
        rotaDto.setDestino(coordenadaDto);

        var paradas = new ArrayList<ParadaDto>();
        rota.getParadas().forEach(parada -> {
            var paradaDto = new ParadaDto();
            paradaDto.setLatitude(parada.getGeoPosicao().getX());
            paradaDto.setLongitude(parada.getGeoPosicao().getY());
            paradaDto.setId(parada.getId());
            paradaDto.setId_parada(parada.getId());
            paradaDto.setNome(parada.getNome());
            paradas.add(paradaDto);
        });
        rotaDto.setParadas(paradas);

        return rotaDto;
    }

    @Override
    public Set<Rota> listByMotorista(Long id) {
        return dao.listByMotorista(id);
    }

    @Override
    public TempoParadaDto tempoAteParada(PosicaoViagemDto posicaoViagemDto) throws ParadaFaltanteException {
        var dto = new TempoParadaDto();

        var embarque = new ParadaDto();
        embarque.setId(posicaoViagemDto.getParada());
        dto.setEmbarque(embarque);
        dto.setViagem(posicaoViagemDto.getViagem());

        var coordenadasParadaDestino = paradaBo.posicaoAtualAteParada(posicaoViagemDto.getViagem(), posicaoViagemDto.getParada());
        if (coordenadasParadaDestino.isEmpty()) {
            throw new ParadaFaltanteException("Você perdeu seu TUPI!");
        }
        if (coordenadasParadaDestino.size() == 1) {
            coordenadasParadaDestino.add(coordenadasParadaDestino.get(0));
            var entity = viagemBo.ultimaPosicaoViagem(posicaoViagemDto.getViagem());
            coordenadasParadaDestino.set(0, entity);
        }

        var request = new StringBuilder();
        if (!coordenadasParadaDestino.isEmpty()) {
            for (var i = 0; i < coordenadasParadaDestino.size(); i++) {
                request.append(HeresMapsUtil.generateWayPoints(coordenadasParadaDestino.get(i).getLatitude(), coordenadasParadaDestino.get(i).getLongitude(), i));
            }
            var js = HeresMapsRequest.timeBetweenWaypoints(request.toString());
            dto.setTempoMotoristaParada(HeresMapsRequest.getTravelTime(js));
        } else {
            dto.setTempoMotoristaParada(0);
        }
        return dto;
    }

    @Override
    public void queroRota(int id_rota, int id_motorista) throws DuplicateConstraintViolationException {
        var has = this.minhaRota(id_rota, id_motorista);
        if (has != null) {
            throw new DuplicateConstraintViolationException("Rota");
        }
        dao.queroRota(id_rota, id_motorista);
    }

    @Override
    public Motorista minhaRota(int id_rota, int id_motorista) {
        return dao.minhaRota(id_rota, id_motorista);
    }

    @Override
    public boolean paradaNaViagem(Long id_viagem, Long id_parada) {
        return dao.paradaNaViagem(id_viagem, id_parada);
    }

    @Override
    public JSONArray getLocation(Long id) {
        var jsObject = new JSONArray();
        dao.getLocation(id).forEach(parada -> {
            var posicoes = new JSONArray();
            posicoes.put(parada.getGeoPosicao().getCoordinate().getX());
            posicoes.put(parada.getGeoPosicao().getCoordinate().getY());
            jsObject.put(posicoes);
        });
        return jsObject;

    }

}
