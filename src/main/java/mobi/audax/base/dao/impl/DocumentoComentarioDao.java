/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.hibernate.SQLQuery;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bean.DocumentoComentarios;
import mobi.audax.base.bean.Historico;
import mobi.audax.base.bean.Motorista;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IDocumentoComentarioDao;
import mobi.audax.base.dao.IDocumentoDao;

/**
 *
 * @author links
 */
@Repository
public class DocumentoComentarioDao extends AbstractHibernateDao<DocumentoComentarios> implements IDocumentoComentarioDao {

	public DocumentoComentarioDao() {
		super(DocumentoComentarios.class);
	}

	@Override
	public List<DocumentoComentarios> comentariosDocumentos(Long id) {
		List<DocumentoComentarios> comentarios = new ArrayList<>();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT documentocomentarios.*\r\n"
				+ "FROM DOCUMENTOCOMENTARIOS\r\n"
				+ "INNER JOIN DOCUMENTO ON DOCUMENTOCOMENTARIOS.DOCUMENTO_ID = DOCUMENTO.ID\r\n"
				+ "INNER JOIN motorista_documento ON motorista_documento.documento_id = DOCUMENTO.id");
		return getCurrentSession().createNativeQuery(sql.toString(), DocumentoComentarios.class).list();
	}

}
