/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.List;

import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.dto.ProximoParadaDto;
import mobi.audax.base.exception.*;
import org.json.JSONObject;

import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.HistoricoDto;
import mobi.audax.base.dto.ParadaPassageiroViagemDto;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.dto.passageiro.HistoricoPassageiroDto;
import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;

import javax.servlet.ServletContext;

/**
 * @author links
 */
public interface IPassageiroViagemBo extends IOperations<PassageiroViagem> {

    List<HistoricoDto> loadByPassageiros(Long id);

    JSONObject listPaginacaoHistorico(int limite, int paginacao, Long id);

    int quantidadeHistoricoTotal(Long id);

    PassageiroViagem inicarViagem(PassageiroViagem passageiroViagem);

    List<HistoricoPassageiroDto> listHistoricoViagem(int limite, int pagina, int id_passageiro);

    PassageiroViagem atualDoPassageiro(Long id_passageiro);

    void passageiroParada(PassageiroViagem entity);

    RotaDto rotaDoPassageiroNaViagem(Long id, Long id_passageiro) throws RouteNotFoundException;

    void cancelarAtual(int id_viagem, int id_passageiro) throws PassageiroSemViagemException, CancelamentoNaoAutorizadoException;

    void finalizarViagem(int id_viagem, int id_passageiro, int id_paradadesembarque) throws PassageiroSemViagemException, PassageiroEmViagemException;

    void paraTerceiros(PassageiroViagem passageiroViagem);

    void guardarPassagem(PassageiroViagem passageiroViagem);

    void confirmarPassageiros(ParadaPassageiroViagemDto ppvd) throws EntityNotFoundException;

    RotaDto confirmarViagem(ServletContext context, PassageiroConfirmarViagemDto confirmarViagemDto) throws PaymentRefusedException, EntityNotFoundException, RouteNotFoundException, CriptoException;

    List<ProximoParadaDto> proximoParada(Viagem viagem, double lat, double lng);

    void autoDesembarque(Viagem viagem);

    PassageiroViagem minhaViagemAtualPassageiro(long id);

    PassageiroViagem byPassagem(Passagem passagem);

}
