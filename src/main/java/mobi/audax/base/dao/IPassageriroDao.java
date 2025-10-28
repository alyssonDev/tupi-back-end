package mobi.audax.base.dao;

import java.util.List;

import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.ConfirmPaymentPixDTO;
import mobi.audax.base.dto.rota.CoordenadaDto;

public interface IPassageriroDao extends IOperations<Passageiro> {

    Passageiro byEmail(String email);

    Passageiro byHash(String hash);

    Passageiro byFireBaseId(String fireBaseId);

    List<CoordenadaDto> viagensFrequentes(Long id_passageiro);

    ConfirmPaymentPixDTO findPushIdEndPassagemIdByEmail(String email);
}
