/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import mobi.audax.base.api.cache.SimpleCacheManager;
import mobi.audax.base.api.firebase.FCM;
import mobi.audax.base.api.socket.SocketIOConnect;
import mobi.audax.base.bean.*;
import mobi.audax.base.bo.*;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IViagemDao;
import mobi.audax.base.dto.FinalizarViagemDto;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.dto.ViagemDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.exception.RouteNotFoundException;
import mobi.audax.base.exception.ViagemFaltanteException;
import mobi.audax.base.util.LogUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class ViagemBo extends AbstractService<Viagem> implements IViagemBo {

    @Autowired
    private IViagemDao dao;
    @Autowired
    private IMotoristaBo motoristaBo;
    @Autowired
    private IViagemParadaBo viagemParadaBo;
    @Autowired
    private IRotaBo rotaBo;
    @Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IPassageiroViagemBo iPassageiroViagemBo;


    public void persistOrUpdateMovimentacao(Viagem entity, double x, double y) {
        dao.persistMovimentacao(entity, x, y);
    }

    @Override
    protected IOperations<Viagem> getDao() {
        return dao;
    }

    @Override
    public int viagensDoMotorista(Long id) {
        return dao.viagensDoMotorista(id);
    }

    public Motorista motoristaAtivaByMotorista(Long id) {
        return dao.motoristaAtivaByMotorista(id);
    }

    public Viagem ativaByMotorista(Long id) {
        return dao.ativaByMotorista(id);
    }

    /**
     * Regra de negócio:\\n 1.O Motorista não pode estar com viagem em aberto
     *
     * @param dto
     * @return Viagem
     * @throws ViagemFaltanteException
     */
    @Transactional(rollbackOn = {Exception.class})
    @Override
    public Viagem iniciarViagem(ViagemDto dto) throws ViagemFaltanteException {
        var has = motoristaAtivaByMotorista(dto.getMotorista());
        if (has == null) {
            var rota = this.rotaBo.load(dto.getRota());
            var motorista = motoristaBo.load(dto.getMotorista());

            var viagem = new Viagem();
            viagem.setDateInicio(new Date());
            viagem.setMotorista(motorista);
            viagem.setRota(rota);
            viagem.setGeoMovimentacao(null);
            viagem = this.persistViagem(viagem);

            // atualiza o push do motorista
            motorista.setPushId(dto.getPush());
            motoristaBo.persist(motorista);

            this.persistOrUpdateMovimentacao(viagem, dto.getPosicao().getLatitude(), dto.getPosicao().getLongitude());

            for (var parada : rota.getParadas()) {
                var viagemParada = new ViagemParada();
                viagemParada.setViagem(viagem);
                viagemParada.setParada(parada);
                viagemParadaBo.inicarViagem(viagemParada);
            }
            return viagem;
        } else {
            throw new ViagemFaltanteException("O motorista já possui uma viagem ativa");
        }
    }

    private Viagem persistViagem(Viagem viagem) {
        return dao.persistViagem(viagem);
    }

    @Override
    public void atualizarPosicao(@NotNull ViagemDto dto) {
        var viagem = new Viagem(dto.getId());
        persistOrUpdateMovimentacao(viagem, dto.getPosicao().getLatitude(), dto.getPosicao().getLongitude());

        // region enviar push para os passageiros que irão embarcar
        var pushs = this.iPassageiroViagemBo.proximoParada(viagem, dto.getPosicao().getLatitude(), dto.getPosicao().getLongitude());
        pushs.forEach(push -> {
            try {

                var key = DigestUtils.md5Hex(push.getPush());
                var cache = SimpleCacheManager.getInstance().get(key);


                // region define enviou ou não envio de notificação
                /**
                 * Regra:
                 * 1. Se nunca enviou pode enviar a notificação;
                 * 2. Se já enviou e a distância que está no cache for menor que 100 ele não pode notificar;
                 * 3. Se já enviou e a distância que está no cache for maior que 100 deve verificar a distancia do push e se for menor que 100 pode enviar.
                 *
                 * Com essa regra a gente consegue contemplar os seguintes tipos de envios:
                 * Quando nunca enviou (1st notificação) e quando estiver muito próximo, no caso menor que 100m (2nd notificação)
                 */
                var canSend = false;
                if (cache == null) {
                    canSend = true;
                } else {
                    var distance = (Double) cache;
                    if (distance > 100) {
                        canSend = push.getDistancia() < 100;
                    }
                }
                // endregion

                if (canSend) {
                    var fcm = new FCM();
                    fcm.addParam(FCM.TITLE, "Seu TUPI está próximo do ponto de encontro");
                    fcm.addParam(FCM.BODY, new ObjectMapper().writeValueAsString(push));
                    fcm.addParam(FCM.ACTION, "PROXIMO");
                    var retorno = fcm.send(push.getPush());
                    System.out.println(retorno);

                    SimpleCacheManager.getInstance().put(key, push.getDistancia());
                }
            } catch (Exception e) {
                System.err.println("Erro na tentativa de envio de PUSH para avisar TUPI próximo");
                e.printStackTrace();
            }
        });
        // endregion

        // region enviar push para os passageiros que irão desembarcar
        this.iPassageiroViagemBo.autoDesembarque(viagem);
        // endregion

        // region enviar socket para o painel
        try {
            var socket = SocketIOConnect.INSTANCE.get();
            if (socket != null) {
                socket.emit("atualizar_motorista", new ObjectMapper().writeValueAsString(dto));
            }
        } catch (Exception ignored) {
            System.out.println("Erro ao tentar atualizar posição do motorista no frontend");
        }
        // endregion
    }

    @Override
    public void finalizarViagem(FinalizarViagemDto finalizarViagemDto) {
        SimpleCacheManager.getInstance().clear();

        var motorista = motoristaAtivaByMotorista(finalizarViagemDto.getMotorista());

        // region Funcionalidade que verificava se existiam passageiros dentro da viagem.
        var passagers = dao.passageirosNaoEmbarcados(finalizarViagemDto.getViagem());
        if (!passagers.isEmpty()) {
            passagers.forEach(data -> {
                try {
                    var passageiro = this.passageiroBo.load(data.getId());
                    this.iPassageiroViagemBo.cancelarAtual(finalizarViagemDto.getViagem().intValue(), passageiro.getId().intValue());

                    var json = new JSONObject();
                    json.put("id", finalizarViagemDto.getViagem());

                    var fcm = new FCM();
                    fcm.addParam(FCM.TITLE, "Seu TUPI foi cancelado");
                    fcm.addParam(FCM.BODY, json.toString());
                    fcm.addParam(FCM.ACTION, "VIAGEM-DESLIGADA");
                    fcm.send(passageiro.getPushId());

                } catch (Exception e) {
                    System.err.println("Tentou cancelar uma viagem de um passageiro que não existia.");
                }
            });
        }
        // endregion

        // region auto desembarque
        this.iPassageiroViagemBo.autoDesembarque(new Viagem(finalizarViagemDto.getViagem()));
        // endregion

        if (motorista != null) {
            var viagem = new Viagem();
            viagem.setId(finalizarViagemDto.getViagem());
            viagem.setConcluido(true);
            viagem.setConcluidoAntesDestino(finalizarViagemDto.isConcluidoAntesDestino());

            dao.updateViagem(viagem);
            persistOrUpdateMovimentacao(viagem, finalizarViagemDto.getPosicao().getLongitude(), finalizarViagemDto.getPosicao().getLatitude());
        }
    }

    @Override
    public List<PassageiroViagemDto> passageirosViagem(Long id_viagem) {
        return dao.passageirosViagem(id_viagem);
    }

    @Override
    public List<TempoParadaDto> comDestinoProximos(Double latitude, Double longitude) {
        return dao.comDestinoProximos(latitude, longitude);
    }

    @Override
    public RotaDto rotaPorViagem(Long id_viagem) throws RouteNotFoundException {
        return rotaBo.gerarRotaDto(carregarRotaPorViagem(id_viagem));
    }

    @Override
    public RotaDto rotaPorViagemEntreParadas(Long id_viagem, Long id_paradainicio, Long id_paradadestino) throws RouteNotFoundException {
        var rota = carregarRotaPorViagemEntreParadas(id_viagem, id_paradainicio, id_paradadestino);
        return rotaBo.gerarRotaDto(rota);
    }

    @Override
    public Rota carregarRotaPorViagem(Long id_viagem) throws RouteNotFoundException {
        var rota = dao.carregarRotaPorViagem(id_viagem);
        if (rota == null || rota.getId() == null) {
            throw new RouteNotFoundException();
        }
        return rota;
    }

    @Override
    public Rota paradasPassadasPorViagem(Long id_viagem) throws RouteNotFoundException {
        var rota = dao.paradasPassadasPorViagem(id_viagem);
        if (rota.getId() == null) {
            throw new RouteNotFoundException();
        }
        return rota;
    }

    @Override
    public Rota carregarRotaPorViagemEntreParadas(Long id_viagem, Long id_paradainicio, Long id_paradadestino) throws RouteNotFoundException {
        var rota = dao.carregarRotaPorViagemEntreParadasChegados(id_viagem, id_paradainicio, id_paradadestino);
        if (rota == null || rota.getId() == null) {
            throw new RouteNotFoundException();
        }
        return rota;
    }

    @Override
    public CoordenadaDto ultimaPosicaoViagem(Long id_viagem) {
        return dao.ultimaPosicaoViagem(id_viagem);
    }

    @Override
    public Viagem viagemAtualDoMotorsita(Long id_motorista) {
        return dao.viagemAtualDoMotorsita(id_motorista);
    }

    @Override
    public Long motoristaDaViagem(Long id_viagem) {
        return dao.motoristaDaViagem(id_viagem);
    }

    @Override
    public void enviarPassageirosParaMotorista(Long id_motorista, PassageiroViagemDto passageiroViagemDto) {
        try {
            var objectMapper = new ObjectMapper();
            var fcm = new FCM();
            fcm.addParam(FCM.TITLE, "Um passageiro vai embarcar");
            fcm.addParam(FCM.BODY, objectMapper.writeValueAsString(passageiroViagemDto));
            fcm.addParam(FCM.ACTION, "PASSAGEIRO");
            var retorno = fcm.send(motoristaBo.load(id_motorista).getPushId());
            LogUtil.out(String.valueOf(retorno), getClass());
        } catch (Exception e) {
            LogUtil.out(e, getClass());
        }
    }

    @Override
    public RotaDto paradasPassadas(Long id) throws RouteNotFoundException {
        return rotaBo.gerarRotaDto(paradasPassadasPorViagem(id));
    }

    @Override
    public void enviarSubidaPassageiro(PassageiroConfirmarViagemDto passageiro) {
        try {
            var objectMapper = new ObjectMapper();
            var fcm = new FCM();
            fcm.addParam(FCM.TITLE, "Você " + (passageiro.isEmbarcou() ? "embarcou" : "não embarcou"));
            fcm.addParam(FCM.BODY, objectMapper.writeValueAsString(passageiro));
            fcm.addParam(FCM.ACTION, "ONIBUS");
            var retorno = fcm.send(passageiroBo.load(passageiro.getPassageiro()).getPushId());
            System.out.println(retorno);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int countFinalizadas() {
        return dao.countFinalizadas();
    }

    @Override
    public List<TempoParadaDto> gerarPossibilidadesDeEmbarque(List<TempoParadaDto> paradasProximasParaEmbarque, List<TempoParadaDto> paradasProximaDoDestino) {
        var result = new ArrayList<TempoParadaDto>();
        paradasProximasParaEmbarque.forEach(embarque -> paradasProximaDoDestino.forEach(desembarque -> {
            if (embarque.getViagem().equals(desembarque.getViagem())
                    && !embarque.getEmbarque().getId().equals(desembarque.getDestino().getId())
                    && embarque.getEmbarque().getId() < desembarque.getDestino().getId()) {

                result.add(
                        TempoParadaDto.builder()
                                .viagem(embarque.getViagem())
                                .embarque(embarque.getEmbarque())
                                .destino(desembarque.getDestino())
                                .motoristaViagem(embarque.getMotoristaViagem())
                                .build()
                );
            }
        }));
        return result;
    }

    @Override
    public int qtdViagensNaRota(Long id_rota) {
        return dao.qtdViagensComRota(id_rota);
    }

    @Override
    public CoordenadaDto posicaoAtualMotorista(Long viagem_id) {
        return dao.posicaoAtualMotorista(viagem_id);
    }

    @Override
    public void forceFinalizarViagem(Long id_motorista) {
        var viagem = viagemAtualDoMotorsita(id_motorista);
        if (viagem != null && viagem.getId() != null) {
            dao.forceFinalizarViagem(viagem.getId());

            // region auto desembarque
            this.iPassageiroViagemBo.autoDesembarque(viagem);
            // endregion
        }
    }

    @Override
    public void fimRota(FinalizarViagemDto finalizarViagemDto) {
        var motorista = motoristaAtivaByMotorista(finalizarViagemDto.getMotorista());
        if (motorista != null) {
            var viagem = new Viagem();
            viagem.setId(finalizarViagemDto.getViagem());
            viagem.setConcluido(true);
            viagem.setConcluidoAntesDestino(finalizarViagemDto.isConcluidoAntesDestino());
            dao.updateViagem(viagem);

            // region auto desembarque
            this.iPassageiroViagemBo.autoDesembarque(viagem);
            // endregion

            persistOrUpdateMovimentacao(viagem, finalizarViagemDto.getPosicao().getLongitude(), finalizarViagemDto.getPosicao().getLatitude());
        }
    }

    @Override
    public double calcularPassagem(double metrosParadaDestino, double segundosParadaDestino, PrecoBase precoBase) {
        var distanciaEmKMs = metrosParadaDestino / 1000.0;
        var valorPelosKMs = distanciaEmKMs * precoBase.getPrecoQuilometroRodado();
        var tempoEmMinutos = segundosParadaDestino / 60.0;
        var valorPelosMinutos = tempoEmMinutos * precoBase.getPrecoMinutoRodado();

        return valorPelosKMs + valorPelosMinutos + precoBase.getPrecoViagem();
    }

    @Override
    public List<PassageiroViagemDto> passageiros(Long viagem) {
        return dao.passageiros(viagem);
    }

    @Override
    public List<Viagem> concluidasMotorista(Motorista motorista, Date inicio, Date fim) {
        return dao.concluidasMotorista(motorista, inicio, fim);
    }

    @Override
    public List<Viagem> concluidas(Date inicio, Date fim) {
        return dao.concluidasMotorista(null, inicio, fim);
    }

    @Override
    public List<Viagem> ativas() {
        return dao.ativas();
    }
}
