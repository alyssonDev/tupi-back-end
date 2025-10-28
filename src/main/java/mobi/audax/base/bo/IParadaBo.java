/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.List;

import mobi.audax.base.bean.Parada;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.passageiro.rota.LocalNomeDto;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.dto.viagem.TempoParadaDto;
import mobi.audax.base.exception.InformacaoFaltanteException;
import mobi.audax.base.exception.ParadaFaltanteException;
import mobi.audax.base.exception.ViagemFaltanteException;

/**
 *
 * @author links
 */
public interface IParadaBo extends IOperations<Parada> {

    List<CoordenadaDto> listViagensAtivasProximas(double latitude, double longitude) throws ViagemFaltanteException;

    List<TempoParadaDto> listViagensAtivasACaminho(LocalNomeDto localNomeDto)
            throws InformacaoFaltanteException, ViagemFaltanteException, ParadaFaltanteException;

    List<CoordenadaDto> posicaoAtualAteParada(Long id_viagem, Long id_parada);

    void softDelete(Parada parada);

    void insertOrUpdate(Parada entity);

}
