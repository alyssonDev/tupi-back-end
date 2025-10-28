/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.dao.impl;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.Cartao;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dao.ICartaoDao;
import mobi.audax.base.util.EncryptorAesGcmPassword;

@Repository
public class CartaoDao extends AbstractHibernateDao<Cartao> implements ICartaoDao {

    public CartaoDao() {
        super(Cartao.class);
    }
    
    @Autowired
    private EncryptorAesGcmPassword encryptorAesGcmPassword;

	@Override
	public List<Cartao> listAllByPassageiroId(Long id) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(Cartao.class);
        var root = cq.from(Cartao.class);
        cq.where(cb.equal(root.join("passageiro").get("id"), id));
        return getResultList(cq, object -> {
            var entities = (List<Cartao>) object;
            entities.forEach(entity -> {
                var cardNumber = entity.getCreditCardNumber();
                try {
                    if(cardNumber != null && cardNumber.length() > 12) {
                        entity.setCreditCardNumber(encryptorAesGcmPassword.decrypt(cardNumber).substring(12));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        });
	}
	
	@Override
	public String findCreditCardTokenById(Long id) {
		
		var sql = new StringBuilder();
		
        sql.append("SELECT ")
                .append("creditCardToken ")
                .append("FROM cartao ")
                .append("WHERE id = :id ");

        var query = getCurrentSession().createSQLQuery(sql.toString());
        query.setParameter("id", id);
        
        return (String) query.getSingleResult();        
	}

}
