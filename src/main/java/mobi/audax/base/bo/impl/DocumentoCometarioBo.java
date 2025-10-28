/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bean.DocumentoComentarios;
import mobi.audax.base.bean.Endereco;
import mobi.audax.base.bo.IDocumentoBo;
import mobi.audax.base.bo.IDocumentoComentarioBo;
import mobi.audax.base.bo.IEnderecoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IDocumentoComentarioDao;
import mobi.audax.base.dao.IDocumentoDao;
import mobi.audax.base.dao.IEnderecoDao;

/**
 *
 * @author links
 */
@Service
public class DocumentoCometarioBo extends AbstractService<DocumentoComentarios> implements IDocumentoComentarioBo {

	@Autowired
	private IDocumentoComentarioDao dao;

	@Override
	protected IOperations<DocumentoComentarios> getDao() {
		return dao;
	}

	@Override
	public List<DocumentoComentarios> comentariosDocumentos(Long id) {
		// TODO Auto-generated method stub
		return dao.comentariosDocumentos(id);
	}


}
