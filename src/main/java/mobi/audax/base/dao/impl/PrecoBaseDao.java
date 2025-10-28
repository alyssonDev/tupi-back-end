/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IPrecoBaseDao;

@Repository
public class PrecoBaseDao extends AbstractHibernateDao<PrecoBase> implements IPrecoBaseDao {

    public PrecoBaseDao() {
        super(PrecoBase.class);
    }

    @Override
    public PrecoBase getLast() {
        var sql = "SELECT * FROM PrecoBase ORDER BY alteracaoEm DESC LIMIT 1";
        return getCurrentSession().createNativeQuery(sql, PrecoBase.class).uniqueResult();
    }
}
