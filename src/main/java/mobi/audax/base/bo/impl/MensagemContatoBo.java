package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.MensagemContato;
import mobi.audax.base.bo.IMensagemContatoBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IMensagemContatoDao;

@Service
public class MensagemContatoBo extends AbstractService<MensagemContato> implements IMensagemContatoBo{

	@Autowired
    private IMensagemContatoDao dao;
	
	@Override
    protected IOperations<MensagemContato> getDao() {
        return dao;
    }
	
}
