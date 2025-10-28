/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.List;

import org.json.JSONObject;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IDocumentoBo extends IOperations<Documento> {

    List<Documento> loadByMotorista(Long id);

    JSONObject listPaginacao(int limite, int paginacao, Long id);

    JSONObject listPaginacaoHistorico(int limite, int paginacao, Long id);

    boolean todosAprovados(Long id);

}
