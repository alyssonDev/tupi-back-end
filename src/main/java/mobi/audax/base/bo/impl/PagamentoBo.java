package mobi.audax.base.bo.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.bo.IPassageiroViagemBo;
import mobi.audax.base.bo.IPassagemBo;

@Service
public class PagamentoBo {
	@Autowired
	private IPassageiroBo passageiroBo;
	@Autowired
	private IPassageiroViagemBo passageiroViagemBo;
	@Autowired
	private IPassagemBo passagemBo;

	

}