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
import mobi.audax.base.bean.Historico;
import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IDocumentoDao;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author links
 */
@Repository
public class DocumentoDao extends AbstractHibernateDao<Documento> implements IDocumentoDao {

    public DocumentoDao() {
        super(Documento.class);
    }

    @Override
    public List<Documento> loadByMotorista(Long id) {
        List<Documento> documentos = new ArrayList<>();
        var sql = "SELECT "
                + " motorista_documento.documento_id "
                + "FROM motorista_documento "
                + "WHERE motorista_documento.motorista_id = :id";
        var query = getCurrentSession().createSQLQuery(sql);
        query.setParameter("id", id);
        query.list().forEach(object -> {
            documentos.add(super.load(((BigInteger) object).longValue()));
        });
        return documentos;
    }

    @Override
    public List<Documento> listPaginacao(int limite, int paginacao, Long id) {
        List<Documento> documentos = new ArrayList<>();
        StringBuilder sql = new StringBuilder();
        sql.append(
                "Select documento.id from documento inner join motorista on motorista.id=:id order by id offset :pagina limit :limite");
        SQLQuery query = getCurrentSession().createSQLQuery(sql.toString());
        query.setParameter("id", id);
        query.setParameter("limite", limite);
        if (paginacao == 1) {
            paginacao = 0;
        } else {
            paginacao = paginacao - 1;
            paginacao = paginacao * 10;
        }
        System.out.println(id);
        System.out.println(limite);
        System.out.println(paginacao);
        query.setParameter("pagina", paginacao);
        List result = query.list();
        for (Object object : result) {
            Object tuple = (Object) object;

            documentos.add(load(((BigInteger) tuple).longValue()));

        }

        return documentos;
    }

}
