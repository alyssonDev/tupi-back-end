/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.action;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bo.IDocumentoBo;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.bo.IRotaBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * @author links
 */
@Getter
@Setter
@Component
public class LocalizacaoSyncAction extends GenericAction {

    private int qtd;
    private RotaDto passadasNaViagem;
    private Viagem viagem;
    private Rota rota;
    private Motorista motorista;
    private List<Motorista> motoristas;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IMotoristaBo motoristaBo;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IRotaBo rotaBo;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IViagemBo viagemBo;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IDocumentoBo documentoBo;

    @Action(value = "prepareMotorista", interceptorRefs = {@InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/motorista/formulario.jsp")})
    public String preparar() {
        try {
            isLogged(request);
            if (this.motorista != null && this.motorista.getId() != null) {
                this.motorista = this.motoristaBo.load(this.motorista.getId());
                this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
                qtd = motoristaBo.quantidadeHistoricoViagem(motorista.getId());
            }
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "mostrarMapa", interceptorRefs = {@InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/motorista/mapa.jsp")})
    public String mostrarMapa() {
        try {
            isLogged(request);
            if (this.motorista != null && this.motorista.getId() != null) {
                if (this.viagem != null && this.viagem.getId() != null) {
                    viagemBo.rotaPorViagem(viagem.getId());
                    passadasNaViagem = viagemBo.paradasPassadas(viagem.getId());
                    System.out.println(passadasNaViagem);
                    System.out.println(passadasNaViagem.getParadas().size());
                }
                this.motorista = this.motoristaBo.load(this.motorista.getId());
                this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "LocalizaocaoMotoristaJSON",
            interceptorRefs = {@InterceptorRef(value = "basicStack")},
            results = {
                    @Result(name = SUCCESS, type = "json")
            })
    public String LocalizaocaoMotoristaJSON() {
        try {
            if (request.getParameter("motorista.id") != null && request.getParameter("motorista.id").length() > 0) {
                this.motorista = this.motoristaBo.load(Long.valueOf(request.getParameter("motorista.id")));

                var jsonOb = rotaBo.getLocation(motorista.getId());

                var response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(jsonOb.toString());

                System.out.println(request.getParameter("caminho"));

                return null;
            }
            jsonReturn = new JsonReturn(false);
            return "success";

        } catch (Exception e) {
            addActionError("Erro ao processar RotaPassageiroRestful informaÃ§Ã£o. Erro: " + e.getMessage());
            e.printStackTrace();
            jsonReturn = new JsonReturn(false);
            return "success";
        }
    }


    @JSON(serialize = false)
    public Motorista getMotorista() {
        return motorista;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        var list = new ArrayList<Keys>();
        list.add(new Keys("email", "E-mail"));
        list.add(new Keys("pessoa.nome", "Nome"));
        return list;
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu(Motorista.class.getSimpleName());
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
