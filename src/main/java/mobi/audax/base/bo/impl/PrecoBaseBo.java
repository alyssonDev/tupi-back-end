/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo.impl;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.bo.IPrecoBaseBo;
import mobi.audax.base.commons.AbstractService;
import mobi.audax.base.commons.IOperations;
import mobi.audax.base.dao.IPrecoBaseDao;

@Service
public class PrecoBaseBo extends AbstractService<PrecoBase> implements IPrecoBaseBo {

	@Autowired
	private IPrecoBaseDao dao;

	@Override
	protected IOperations<PrecoBase> getDao() {
		return dao;
	}

	@Override
	public JSONObject alterarPrecoBase(HttpServletRequest request) {
		JSONObject entity = null;
		var base = this.getLast();
		if (request.getParameter("precoBase.precoViagem") != null) {
			base.setPrecoViagem(Double.valueOf(request.getParameter("precoBase.precoViagem")));
			entity = new JSONObject();
		} else if (request.getParameter("precoBase.precoMinutoRodado") != null) {
			base.setPrecoMinutoRodado(Double.valueOf(request.getParameter("precoBase.precoMinutoRodado")));
			entity = new JSONObject();
		} else if (request.getParameter("precoBase.taxaCancelamento") != null) {
			base.setTaxaCancelamento(Double.valueOf(request.getParameter("precoBase.taxaCancelamento")));
			entity = new JSONObject();
		} else if (request.getParameter("precoBase.precoQuilometroRodado") != null) {
			base.setPrecoQuilometroRodado(Double.valueOf(request.getParameter("precoBase.precoQuilometroRodado")));
			entity = new JSONObject();
		} else if (request.getParameter("precoBase.percentualCobradoCorrida") != null) {
			base.setPercentualCobradoCorrida(Double.valueOf(request.getParameter("precoBase.percentualCobradoCorrida")));
			entity = new JSONObject();
		}
		persist(base);

		return entity;
	}

	@Override
	public PrecoBase getLast() {
		return dao.getLast();
	}

}
