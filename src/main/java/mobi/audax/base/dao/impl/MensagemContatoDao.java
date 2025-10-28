package mobi.audax.base.dao.impl;

import org.springframework.stereotype.Repository;

import mobi.audax.base.bean.MensagemContato;
import mobi.audax.base.commons.AbstractHibernateDao;
import mobi.audax.base.dao.IMensagemContatoDao;

@Repository
public class MensagemContatoDao extends AbstractHibernateDao<MensagemContato> implements IMensagemContatoDao {

    public MensagemContatoDao() {
        super(MensagemContato.class);
    }

}
