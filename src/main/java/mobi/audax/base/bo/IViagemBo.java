/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.FinalizarViagemDto;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.dto.ViagemDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.exception.RouteNotFoundException;
import mobi.audax.base.exception.ViagemFaltanteException;

import java.util.Date;
import java.util.List;

/**
 * @author links
 */
public interface IViagemBo extends IOperations<Viagem> {

    int viagensDoMotorista(Long id);

    Viagem iniciarViagem(ViagemDto viagemDto) throws ViagemFaltanteException;

    void atualizarPosicao(ViagemDto viagemDto);

    void finalizarViagem(FinalizarViagemDto finalizarViagemDto);

    List<PassageiroViagemDto> passageirosViagem(Long id_viagem);

    List<TempoParadaDto> comDestinoProximos(Double latitude, Double longitude);

    RotaDto rotaPorViagem(Long id_viagem) throws RouteNotFoundException;

    Rota carregarRotaPorViagem(Long id_viagem) throws RouteNotFoundException;

    CoordenadaDto ultimaPosicaoViagem(Long id_viagem);

    RotaDto rotaPorViagemEntreParadas(Long id_viagem, Long id_paradainicio, Long id_paradadestino) throws RouteNotFoundException;

    Rota carregarRotaPorViagemEntreParadas(Long id_viagem, Long id_paradainicio, Long id_paradadestino) throws RouteNotFoundException;

    Viagem viagemAtualDoMotorsita(Long id_motorista);

    Long motoristaDaViagem(Long id_viagem);

    void enviarPassageirosParaMotorista(Long id_motorista, PassageiroViagemDto passageiroViagemDto);

    RotaDto paradasPassadas(Long id) throws RouteNotFoundException;

    Rota paradasPassadasPorViagem(Long id_viagem) throws RouteNotFoundException;

    void enviarSubidaPassageiro(PassageiroConfirmarViagemDto passageiro);

    int countFinalizadas();

    List<TempoParadaDto> gerarPossibilidadesDeEmbarque(List<TempoParadaDto> paradasProximasParaEmbarque, List<TempoParadaDto> paradasProximaDoDestino);

    int qtdViagensNaRota(Long id);

    CoordenadaDto posicaoAtualMotorista(Long viagem_id);

    void forceFinalizarViagem(Long id_viagem);

    void fimRota(FinalizarViagemDto finalizarViagemDto);

    double calcularPassagem(double metrosParadaDestino, double segundosParadaDestino, PrecoBase precoBase);

    List<PassageiroViagemDto> passageiros(Long viagem);

    List<Viagem> concluidasMotorista(Motorista motorista, Date inicio, Date fim);

    List<Viagem> concluidas(Date inicio, Date fim);

    List<Viagem> ativas();

}
