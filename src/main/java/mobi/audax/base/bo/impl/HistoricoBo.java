/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Historico;
import mobi.audax.base.bo.IHistoricoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IHistoricoDao;

/**
 *
 * @author links
 */
@Service
public class HistoricoBo extends AbstractService<Historico> implements IHistoricoBo {

    @Autowired
    private IHistoricoDao dao;

    @Override
    protected IOperations<Historico> getDao() {
        return dao;
    }

    @Override
    public List<Historico> listPorPassageiro(Long id) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public List<Historico> loadByPassageiro(Long id) {
        // TODO Auto-generated method stub
        return null;
    }

}
