/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.bo.impl;

import mobi.audax.base.bean.Banco;
import mobi.audax.base.bo.IBancoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IBancoDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 *
 * @author links
 */
@Service
public class BancoBo extends AbstractService<Banco> implements IBancoBo {

    @Autowired
    private IBancoDao dao;

    @Override
    protected IOperations<Banco> getDao() {
        return dao;
    }

}
