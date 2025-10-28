package mobi.audax.base.action;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import mobi.audax.base.bean.MensagemContato;
import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bo.IMensagemContatoBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.util.helper.Keys;

@Component
public class MensagemContatoAction extends GenericAction {

    private MensagemContato mensagemContato;

    @Autowired
    private IMensagemContatoBo mensagemContatoBo;

    @Action(value = "enviarMensagemContato",
            interceptorRefs = {
                @InterceptorRef(value = "fileUploadStack")
                ,
                @InterceptorRef(value = "basicStack")},
            results = {
                @Result(name = SUCCESS, location = "/app/contato/index.jsp")
                ,
                 @Result(name = ERROR, location = "/app/notify/")
            })
    public String persist() {
        try {
            mensagemContatoBo.persist(mensagemContato);
            mensagemContato = null;
            addActionMessage("Mensagem enviada com sucesso.");
        } catch (Exception e) {
            addActionError("Erro ao processar a informação. Erro: " + e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }


	
    public MensagemContato getMensagemContato() {
		return mensagemContato;
	}
	public void setMensagemContato(MensagemContato mensagemContato) {
		this.mensagemContato = mensagemContato;
	}

	@JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        List<Keys> list = new ArrayList<>();
        list.add(new Keys("nome", "Nome"));
        return list;
    }

	 @Override
	 public void prepare() throws Exception {
		 super.setUserMenu(MensagemContato.class.getSimpleName());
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