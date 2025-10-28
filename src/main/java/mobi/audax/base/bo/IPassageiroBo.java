package mobi.audax.base.bo;

import java.util.List;

import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.ConfirmPaymentPixDTO;
import mobi.audax.base.dto.passageiro.PassageiroUpdate;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.exception.SenhaException;

public interface IPassageiroBo extends IOperations<Passageiro> {

    Passageiro persistOrThrow(Passageiro passageiro) throws Exception;

    Passageiro byEmail(String email);

    Passageiro byHash(String hash);

    Passageiro refreshJwt(String hash) throws LoginExpiradoException;

    Passageiro login(String email, String senha, String pushToken) throws LoginException, SenhaException;

    String genereHash();

    Passageiro loginGoogle(String fireBaseId, String pushToken) throws LoginException;

    List<CoordenadaDto> viagensFrequentes(Long id_passageiro);

    Passageiro create(Passageiro passageiro) throws DuplicateConstraintViolationException;

    Passageiro update(PassageiroUpdate passageiro) throws EntityNotFoundException;

    void recuperarSenha(String email) throws LoginException;
    
    void updatePassword(long id, String senha);
    
    ConfirmPaymentPixDTO findPushIdEndPassagemIdByEmail(String email);
}
