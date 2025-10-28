/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.dao.impl;

import mobi.audax.base.bean.ContaBancaria;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IContaBancariaDao;
import org.springframework.stereotype.Repository;

/**
 *
 * @author links
 */
@Repository
public class ContaBancariaDao extends AbstractHibernateDao<ContaBancaria> implements IContaBancariaDao {

    public ContaBancariaDao() {
        super(ContaBancaria.class);
    }
    
}
