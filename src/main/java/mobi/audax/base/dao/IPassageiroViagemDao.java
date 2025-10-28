/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;

import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bean.ViagemParada;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.HistoricoDto;
import mobi.audax.base.dto.ProximoParadaDto;
import mobi.audax.base.dto.passageiro.HistoricoPassageiroDto;
import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;

/**
 * @author links
 */
public interface IPassageiroViagemDao extends IOperations<PassageiroViagem> {

    List<HistoricoDto> loadByPassageiro(Long id);

    List<HistoricoDto> listPaginacaoHistorico(int limite, int paginacao, Long id);

    int quantidadeHistoricoTotal(Long id);

    PassageiroViagem inicarViagem(PassageiroViagem passageiroViagem);

    List<HistoricoPassageiroDto> listHistoricoViagem(int limite, int pagina, int id_passageiro);

    PassageiroViagem atualDoPassageiro(Long id_passageiro);

    ViagemParada idParadaDesembarqueByViagemParada(Long id, Long id_parada);

    void passageiroParada(PassageiroViagem entity);

    PassageiroViagem paradasDoPassageiro(Long id_passageiro, Long id_viagem);

    void cancelarAtual(PassageiroViagem passageiroViagem);

    ViagemParada idParadaDesembarque(Long id, Long id_passageiroviagem);

    void finalizarViagem(PassageiroViagem passageiroViagem, Long paradaDesembarque);

    PassageiroViagem atualDoPassageiroEmbarcado(Long valueOf, Long long1);

    Object paraTerceiros(PassageiroViagem passageiroViagem);

    void atualizarValorPassagem(PassageiroViagem passageiroViagem);

    void guardarPassagem(PassageiroViagem passageiroViagem);

    List<ProximoParadaDto> proximoParada(Viagem viagem, double lat, double lng);

    List<ProximoParadaDto> autoDesembarque(Viagem viagem);

    PassageiroViagem minhaViagemAtualPassageiro(long id, List<Viagem> viagens);

    PassageiroViagem byPassagem(Passagem passagem);

}
