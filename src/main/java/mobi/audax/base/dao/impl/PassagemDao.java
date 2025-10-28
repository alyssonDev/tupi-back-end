/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.util.List;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Passagem;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IPassagemDao;

@Repository
public class PassagemDao extends AbstractHibernateDao<Passagem> implements IPassagemDao {

    public PassagemDao() {
        super(Passagem.class);
    }

    @Override
    public List<Passagem> byIds(List<Long> ids) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Passagem.class);
        var root = cq.from(Passagem.class);
        cq.where(cb.and(root.get("id").in(ids)));
        cq.orderBy(cb.asc(root.get("dataPagamento")));
        return getResultList(cq);
    }

}
