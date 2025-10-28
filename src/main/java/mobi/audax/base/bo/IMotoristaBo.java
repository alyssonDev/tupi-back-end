/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.List;

import org.json.JSONArray;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.GanhosMotoristaMes;
import mobi.audax.base.dto.dashboard.DashBoardDto;
import mobi.audax.base.dto.motorista.MotoristaLoginDto;
import mobi.audax.base.exception.AccessDeniedException;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.exception.SenhaException;
import mobi.audax.base.util.Consulta;

/**
 *
 * @author links
 */
public interface IMotoristaBo extends IOperations<Motorista> {

    Motorista persistOrThrow(Motorista motorista) throws Exception;

    Motorista byEmail(String email) throws NullPointerException;

    Motorista byHash(String hash);

    MotoristaLoginDto login(String email, String senha, String pushId) throws LoginException, SenhaException, AccessDeniedException;

    Motorista refreshJwt(String hash) throws LoginExpiradoException;

    List<Motorista> listSolicitante(Consulta consulta);

    List<Motorista> listAprovado(Consulta consulta);

    int quantidadeHistoricoViagem(Long id);

    DashBoardDto carregarDash();

    JSONArray listPaginacao(int limite, int paginacao, Long id);

    GanhosMotoristaMes ganhosMes(Long id_motorista);

    Motorista create(Motorista motorista) throws DuplicateConstraintViolationException;

    void recuperarSenha(String email) throws LoginException;

    void updatePassword(long id, String senha);
    
    List<Motorista> aprovados();
    
}
