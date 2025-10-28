/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.bo;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.commons.IOperations;

/**
 *
 * @author links
 */
public interface IPrecoBaseBo extends IOperations<PrecoBase> {

	JSONObject alterarPrecoBase(HttpServletRequest request);

	PrecoBase getLast();


}
