/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.dao.impl;

import mobi.audax.base.bean.Banco;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IBancoDao;
import org.springframework.stereotype.Repository;

/**
 *
 * @author links
 */
@Repository
public class BancoDao extends AbstractHibernateDao<Banco> implements IBancoDao {

    public BancoDao() {
        super(Banco.class);
    }
}
