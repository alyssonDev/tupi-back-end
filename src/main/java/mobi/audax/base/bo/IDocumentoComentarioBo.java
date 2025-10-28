/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bean.DocumentoComentarios;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IDocumentoComentarioBo extends IOperations<DocumentoComentarios> {

	List<DocumentoComentarios> comentariosDocumentos(Long id);

	
	
	

}
