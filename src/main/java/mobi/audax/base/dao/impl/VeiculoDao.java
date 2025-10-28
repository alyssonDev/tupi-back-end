/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Veiculo;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IVeiculoDao;

/**
 *
 * @author links
 */
@Repository
public class VeiculoDao extends AbstractHibernateDao<Veiculo> implements IVeiculoDao {

    public VeiculoDao() {
        super(Veiculo.class);
    }

}
