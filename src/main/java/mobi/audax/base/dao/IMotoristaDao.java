/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dto.GanhosMotoristaMes;
import mobi.audax.base.dto.motorista.HistoricoMotoristaDto;
import mobi.audax.base.util.Consulta;

/**
 *
 * @author links
 */
public interface IMotoristaDao extends IOperations<Motorista> {

    Motorista byEmail(String email);

    Motorista byHash(String hash);

    List<Motorista> listSolicitante(Consulta consulta);

    List<Motorista> listAprovado(Consulta consulta);

    int quantidadeHistoricoViagem(Long id);

    List<Motorista> listOnlines();

    List<Motorista> listCadastrados();

    List<HistoricoMotoristaDto> listPaginacao(int limite, int paginacao, Long id);

    GanhosMotoristaMes ganhosMes(Long id_motorista);
    
    List<Motorista> aprovados();
}
