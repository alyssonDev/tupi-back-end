/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;

import mobi.audax.base.bean.Parada;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;

/**
 *
 * @author links
 */
public interface IParadaDao extends IOperations<Parada> {

    List<TempoParadaDto> listViagensAtivasProximas(double latitude, double longitude);

    List<CoordenadaDto> posicaoAtualAteCoordenada(Long id_viagem, Long id_parada);

    List<CoordenadaDto> paradaAteDestinoNaViagem(Long id_viagem, Long id_parada, Long id_destino);

    void removerDaRota(Long id);

    void insertOrUpdate(Parada entity);

}
