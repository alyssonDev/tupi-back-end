/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import mobi.audax.base.bean.ViagemParada;
import mobi.audax.base.bo.IViagemParadaBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IViagemParadaDao;

@Service
public class ViagemParadaBo extends AbstractService<ViagemParada> implements IViagemParadaBo {

    @Autowired
    private IViagemParadaDao dao;

    @Override
    protected IOperations<ViagemParada> getDao() {
        return dao;
    }

    @Override
    public ViagemParada inicarViagem(ViagemParada viagemParada) {
        try {
            return dao.iniciarViagem(viagemParada);
        } catch (DataIntegrityViolationException e) {
            return null;
        }
    }

    @Override
    public ViagemParada getPorViagem(Long id_viagem, Long id_parada) {
        return dao.getPorViagem(id_viagem, id_parada);
    }

    @Override
    public void passouNaParada(ViagemParada viagemParada) {
        dao.passouNaParada(viagemParada);
    }
}
