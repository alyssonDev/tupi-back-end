/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.Veiculo;
import mobi.audax.base.bo.IVeiculoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IVeiculoDao;
import mobi.audax.base.exception.EntityNotFoundException;

/**
 *
 * @author links
 */
@Service
public class VeiculoBo extends AbstractService<Veiculo> implements IVeiculoBo {

    @Autowired
    private IVeiculoDao dao;

    @Override
    protected IOperations<Veiculo> getDao() {
        return dao;
    }

    @Override
    public Veiculo update(Long id, Veiculo entity) throws EntityNotFoundException {
        var older = super.load(id);
        if (older == null) {
            throw new EntityNotFoundException("Veículo");
        }
        entity.setId(id);
        entity.setFileFotoVeiculo(older.getFileFotoVeiculo());
        return super.persist(entity);
    }

}
