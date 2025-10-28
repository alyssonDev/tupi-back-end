package mobi.audax.base.bo.impl;

import mobi.audax.base.api.heres.HeresMapsRequest;
import mobi.audax.base.api.heres.HeresMapsUtil;
import mobi.audax.base.bean.Parada;
import mobi.audax.base.bo.IParadaBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IParadaDao;
import mobi.audax.base.dto.passageiro.rota.LocalNomeDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.exception.InformacaoFaltanteException;
import mobi.audax.base.exception.ParadaFaltanteException;
import mobi.audax.base.exception.ViagemFaltanteException;
import org.hibernate.exception.ConstraintViolationException;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class ParadaBo extends AbstractService<Parada> implements IParadaBo {

    @Autowired
    private IParadaDao dao;
    @Autowired
    private IViagemBo viagemBo;

    @Override
    protected IOperations<Parada> getDao() {
        return dao;
    }

    @Override
    public List<CoordenadaDto> listViagensAtivasProximas(double latitude, double longitude) throws ViagemFaltanteException {
        var posicaoViagemDtos = dao.listViagensAtivasProximas(latitude, longitude);
        if (posicaoViagemDtos.isEmpty()) {
            throw new ViagemFaltanteException("No momento não existem viagens proximas a você!");
        }
        var coordenadaDtos = new ArrayList<CoordenadaDto>();
        posicaoViagemDtos.forEach(viagem -> {
            var coordenadaDto = new CoordenadaDto();
            coordenadaDto.setLatitude(viagem.getEmbarque().getLatitude());
            coordenadaDto.setLongitude(viagem.getEmbarque().getLongitude());
            coordenadaDtos.add(coordenadaDto);
        });
        return coordenadaDtos;
    }

    @Override
    public List<TempoParadaDto> listViagensAtivasACaminho(@NotNull LocalNomeDto localNomeDto) throws InformacaoFaltanteException, ViagemFaltanteException, ParadaFaltanteException {
        if (localNomeDto.getLatitude() == null || localNomeDto.getLongitude() == null) {
            throw new InformacaoFaltanteException("Sem dados suficientes!");
        }

        var paradasProximasParaEmbarque = dao.listViagensAtivasProximas(localNomeDto.getLatitude(), localNomeDto.getLongitude());
        if (paradasProximasParaEmbarque.isEmpty()) {
            throw new ParadaFaltanteException("No momento não existem viagens proximas a você!");
        }

        var paradasProximaDoDestino = viagemBo.comDestinoProximos(localNomeDto.getDestino().getLatitude(), localNomeDto.getDestino().getLongitude());
        if (paradasProximaDoDestino.isEmpty()) {
            throw new ViagemFaltanteException("No momento não existem viagens para esse destino!");
        }

        var possibilidadesEmbarque = viagemBo.gerarPossibilidadesDeEmbarque(paradasProximasParaEmbarque, paradasProximaDoDestino);
        System.out.println("Possibilidades: " + possibilidadesEmbarque.size());

        possibilidadesEmbarque.forEach(parada -> {
            var coordenadasMotoristaParada = posicaoAtualAteParada(parada.getViagem(), parada.getEmbarque().getId());

            var tempo = HeresMapsUtil.generateRequest(coordenadasMotoristaParada);
            if (tempo != null && tempo.length() > 1) {
                parada.setTempoMotoristaParada(tempoMotoristaAteParada(tempo));
            }
            var coordenadasParadaDestino = paradaAteDestinoNaViagem(parada.getViagem(), parada.getEmbarque().getId(), parada.getDestino().getId());
            tempo = HeresMapsUtil.generateRequest(coordenadasParadaDestino);
            if (tempo != null && tempo.length() > 1) {
                var js = tempoParadaAteDestino(tempo);
                parada.setTempoParadaDestino(HeresMapsRequest.getTravelTime(js));
                parada.setDistanciaParadaDestino(HeresMapsRequest.getTravelDistance(js));
            }
        });
        return possibilidadesEmbarque;
    }

    @Override
    public List<CoordenadaDto> posicaoAtualAteParada(Long id_viagem, Long id_parada) {
        return dao.posicaoAtualAteCoordenada(id_viagem, id_parada);
    }

    private List<CoordenadaDto> paradaAteDestinoNaViagem(Long id_viagem, Long id_parada, Long id_destido) {
        return dao.paradaAteDestinoNaViagem(id_viagem, id_parada, id_destido);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void delete(long entityId) {
        dao.removerDaRota(entityId);
        super.delete(entityId);
    }

    @Transactional(rollbackOn = Exception.class)
    @Override
    public void softDelete(@NotNull Parada parada)  {
        dao.removerDaRota(parada.getId());
        parada.setDeleted(true);
        super.persist(parada);

    }

    private int tempoMotoristaAteParada(String request) {
        var js = HeresMapsRequest.timeBetweenWaypoints(request);
        return HeresMapsRequest.getTravelTime(js);
    }

    private JSONObject tempoParadaAteDestino(String request) {
        return HeresMapsRequest.timeBetweenWaypoints(request);
    }

    @Override
    public void insertOrUpdate(Parada entity) {
        dao.insertOrUpdate(entity);
    }
}
