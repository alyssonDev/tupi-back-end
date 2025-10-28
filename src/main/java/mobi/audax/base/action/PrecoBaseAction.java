/*
  * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.action;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.bo.IPrecoBaseBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;
import org.springframework.stereotype.Component;

@Component
public class PrecoBaseAction extends GenericAction {

    private PrecoBase precoBase;
    private List<PrecoBase> precoBases;

    @Autowired
    private IPrecoBaseBo precoBaseBo;

    @Action(value = "preparePrecoBase", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = ERROR, location = "/app/notify/"),
        @Result(name = SUCCESS, location = "/app/preco_base/")})
    public String preparar() {
        try {
            isLogged(request);
            precoBases = this.precoBaseBo.listall();
            if (!precoBases.isEmpty()) {
                this.precoBase = precoBases.get(0);
            }
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "persistPrecoBase", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, location = "/app/notify/"),
        @Result(name = ERROR, location = "/app/notify/")})
    public String persist() {
        try {
            isLogged(request);

            precoBase.setPrecoMinutoRodado(Double.valueOf(request.getParameter("precoBase.precoMinutoRodado")));
            precoBase.setPrecoViagem(Double.valueOf(request.getParameter("precoBase.precoViagem")));
            precoBase.setTaxaCancelamento(Double.valueOf(request.getParameter("precoBase.taxaCancelamento")));
            precoBase.setPrecoQuilometroRodado(Double.valueOf(request.getParameter("precoBase.precoQuilometroRodado")));
            precoBase.setPercentualCobradoCorrida(Double.valueOf(request.getParameter("precoBase.percentualCobradoCorrida")));
            precoBase.setMinutosCancelamento(Integer.parseInt(request.getParameter("precoBase.minutosCancelamento")));
            this.precoBaseBo.persist(precoBase);

            addActionMessage("Registro salvo com sucesso.");
            setRedirectURL("cadastraveis");
        } catch (Exception e) {

            e.printStackTrace();
            addActionError("Erro ao processar o registro [persist]. Causa: " + e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }

    @Action(value = "persistirPrecobaseJson", results = {
        @Result(name = {"success"}, type = "json")})
    public String getTransportadoraByContratante() {
        try {

            JSONObject entity = precoBaseBo.alterarPrecoBase(request);

            if (entity != null) {
                HttpServletResponse response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(entity.toString());
                return null;
            } else {

                jsonReturn = new JsonReturn(false);
                return "success";
            }

        } catch (Exception e) {
            addActionError("Erro ao processar RotaPassageiroRestful informação. Erro: " + e.getMessage());
            e.printStackTrace();
            jsonReturn = new JsonReturn(false);
            return "success";
        }
    }

    @JSON(serialize = false)
    public PrecoBase getPrecoBase() {
        return precoBase;
    }

    public void setPrecoBase(PrecoBase PrecoBase) {
        this.precoBase = PrecoBase;
    }

    public List<PrecoBase> getPrecoBases() {
        return precoBases;
    }

    public void setPrecoBases(List<PrecoBase> usuarios) {
        this.precoBases = usuarios;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn();
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        List<Keys> list = new ArrayList<>();
        return list;
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu("Cadastraveis");
    }

    @Override
    public void setServletRequest(HttpServletRequest hsr) {
        GenericAction.request = hsr;
    }

    @Override
    public void setServletResponse(HttpServletResponse hsr) {
        GenericAction.response = hsr;
    }
}
