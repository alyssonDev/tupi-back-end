/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bo.IDocumentoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IDocumentoDao;

/**
 *
 * @author links
 */
@Service
public class DocumentoBo extends AbstractService<Documento> implements IDocumentoBo {

    @Autowired
    private IDocumentoDao dao;

    @Override
    protected IOperations<Documento> getDao() {
        return dao;
    }

    @Override
    public List<Documento> loadByMotorista(Long id) {
        return dao.loadByMotorista(id);
    }

    @Override
    public Documento persist(Documento entity) {
        entity.setEnviado_at(new Date());
        return super.persist(entity); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    @Override
    public List<Documento> persist(List<Documento> entities) {
        for (var e : entities) {
            e.setEnviado_at(new Date());
        }
        return super.persist(entities); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
    }

    @Override
    public JSONObject listPaginacao(int limite, int paginacao, Long id) {
        List<Documento> documentos = dao.listPaginacao(limite, paginacao, id);
        JSONObject js = new JSONObject();
        JSONArray entity = new JSONArray();
        documentos.forEach(doc -> {
            JSONObject obj = new JSONObject();
            obj.put("id", doc.getId());
            entity.put(obj);
        });
        js.put("documento", entity);
        return js;
    }

    @Override
    public JSONObject listPaginacaoHistorico(int limite, int paginacao, Long id) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public boolean todosAprovados(Long id) {
        var documentos = loadByMotorista(id);
        documentos = documentos.stream().filter(doc -> doc.isAprovado() == false).collect(Collectors.toList());
        return documentos.size() <= 0;
    }

}
