/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.bo.impl;

import mobi.audax.base.bean.ContaBancaria;
import mobi.audax.base.bo.IContaBancariaBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IContaBancariaDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author links
 */
@Service
public class ContaBancariaBo extends AbstractService<ContaBancaria> implements IContaBancariaBo {

    @Autowired
    private IContaBancariaDao dao;

    @Override
    protected IOperations<ContaBancaria> getDao() {
        return dao;
    }
    
}
