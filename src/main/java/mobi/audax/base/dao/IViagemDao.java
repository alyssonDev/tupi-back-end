/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.Date;
import java.util.List;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;

/**
 *
 * @author links
 */
public interface IViagemDao extends IOperations<Viagem> {

    int viagensDoMotorista(Long id);

    Motorista motoristaAtivaByMotorista(Long id);

    void persistMovimentacao(Viagem viagem, double x, double y);

    Viagem persistViagem(Viagem viagem);

    void updateViagem(Viagem viagem);

    Viagem ativaByMotorista(Long id);

    List<TempoParadaDto> comDestinoProximos(Double latitude, Double longitude);

    Rota carregarRotaPorViagem(Long id_viagem);

    CoordenadaDto ultimaPosicaoViagem(Long id_viagem);

    Rota carregarRotaPorViagemEntreParadas(Long id_viagem, Long id_paradainicio, Long id_paradainicio2);

    Viagem viagemAtualDoMotorsita(Long id_motorista);

    Long motoristaDaViagem(Long id_viagem);

    Rota paradasPassadasPorViagem(Long id_viagem);

    int countFinalizadas();

    int qtdViagensComRota(Long id_rota);

    List<PassageiroViagemDto> passageirosViagem(Long id_viagem);

    List<PassageiroViagemDto> passageirosNaoEmbarcados(Long id_viagem);

    Rota carregarRotaPorViagemEntreParadasChegados(Long id_viagem, Long id_paradainicio, Long id_paradadestino);

    CoordenadaDto posicaoAtualMotorista(Long viagem_id);

    void forceFinalizarViagem(Long id_viagem);

    List<PassageiroViagemDto> passageiros(Long viagem);
    
    List<Viagem> concluidasMotorista(Motorista motorista, Date inicio, Date fim);

    List<Viagem> ativas();

}
