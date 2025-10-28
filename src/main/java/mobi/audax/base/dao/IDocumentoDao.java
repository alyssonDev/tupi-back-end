/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao;

import java.util.List;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IDocumentoDao extends IOperations<Documento> {

	List<Documento> loadByMotorista(Long id);

	List<Documento> listPaginacao(int limite, int paginacao, Long id);

}
