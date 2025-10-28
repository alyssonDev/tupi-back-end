/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.action;

import mobi.audax.base.bean.Historico;
import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.bo.IPassageiroViagemBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.dto.HistoricoDto;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.util.Consulta;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;
import org.apache.struts2.ServletActionContext;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.hibernate.criterion.Order;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * @author links
 */
@Component
public class PassageiroAction extends GenericAction {

    private int quantidadeHistorico;
    private RotaDto passadasNaViagem;
    private Viagem viagem;
    private Passageiro passageiro;
    private List<Passageiro> passageiros;
    private PassageiroViagem passageiroTrips;
    private Historico historico;
    private List<HistoricoDto> passageiroViagem;
    private List<Historico> historicos;

    @Autowired
    private IPassageiroViagemBo passageiroViagemBo;
    @Autowired
    private IPassageiroBo passageiroBo;

    @Action(value = "preparePassageiro", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/passageiro/formulario.jsp")})
    public String preparar() {
        try {
            isLogged(request);
            if (this.passageiro != null && this.passageiro.getId() != null) {
                this.passageiro = this.passageiroBo.load(this.passageiro.getId());
                passageiroViagem = passageiroViagemBo.loadByPassageiros(passageiro.getId());
                quantidadeHistorico = passageiroViagemBo.quantidadeHistoricoTotal(passageiro.getId());

            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "listPassageiro", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/passageiro/")})
    public String list() {
        try {
            isLogged(request);
            if (getConsulta() == null) {
                var field = (String) getCamposConsultaEnum().get(0).getKey();
                setConsulta(new Consulta(field));
            }
            var consulta = getConsulta();
            consulta.addAliasTable("pessoa", "pessoa");
            consulta.addOrder(Order.asc("pessoa.nome"));
            passageiros = passageiroBo.list(consulta);
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "listHistoricoPassageiroJSON", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = SUCCESS, type = "json")})
    public String listDocumentosJSON() {
        try {
            if (request.getParameter("limite") != null && request.getParameter("paginacao") != null) {

                int limite = Integer.valueOf(request.getParameter("limite"));
                int paginacao = Integer.valueOf(request.getParameter("paginacao"));
                Long id = Long.valueOf(request.getParameter("idMoto"));

                JSONObject historico = passageiroViagemBo.listPaginacaoHistorico(limite, paginacao, id);

                HttpServletResponse response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(historico.toString());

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

    @Action(value = "mostrarMapaPassageiro", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/passageiro/mapa.jsp")})
    public String mostrarMapaPassageiro() {
        try {
            isLogged(request);
            if (this.passageiro != null && this.passageiro.getId() != null) {
                if (this.passageiroTrips != null && this.passageiroTrips.getId() != null) {

                    // viagemBo.rotaPorViagem(viagem.getId());
                    // passadasNaViagem = viagemBo.paradasPassadas(viagem.getId());
                    passadasNaViagem = passageiroViagemBo.rotaDoPassageiroNaViagem(passageiroTrips.getId(),
                            passageiro.getId());

                }
            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @JSON(serialize = false)
    public Passageiro getPassageiro() {
        return passageiro;
    }

    public void setPassageiro(Passageiro Passageiro) {
        this.passageiro = Passageiro;
    }

    public List<Passageiro> getPassageiros() {
        return passageiros;
    }

    public void setPassageiros(List<Passageiro> usuarios) {
        this.passageiros = usuarios;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        List<Keys> list = new ArrayList<>();
        list.add(new Keys("pessoa.nome", "Nome"));
        list.add(new Keys("email", "E-mail"));
        list.add(new Keys("cidade", "Cidade"));
        return list;
    }

    public int getQuantidadeHistorico() {
        return quantidadeHistorico;
    }

    public void setQuantidadeHistorico(int quantidadeHistorico) {
        this.quantidadeHistorico = quantidadeHistorico;
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu(Passageiro.class.getSimpleName());
    }

    @Override
    public void setServletRequest(HttpServletRequest hsr) {
        GenericAction.request = hsr;
    }

    @Override
    public void setServletResponse(HttpServletResponse hsr) {
        GenericAction.response = hsr;
    }

    public Historico getHistorico() {
        return historico;
    }

    public void setHistorico(Historico historico) {
        this.historico = historico;
    }

    public List<Historico> getHistoricos() {
        return historicos;
    }

    public void setHistoricos(List<Historico> historicos) {
        this.historicos = historicos;
    }

    public RotaDto getPassadasNaViagem() {
        return passadasNaViagem;
    }

    public void setPassadasNaViagem(RotaDto passadasNaViagem) {
        this.passadasNaViagem = passadasNaViagem;
    }

    public Viagem getViagem() {
        return viagem;
    }

    public void setViagem(Viagem viagem) {
        this.viagem = viagem;
    }

    public PassageiroViagem getPassageiroTrips() {
        return passageiroTrips;
    }

    public void setPassageiroTrips(PassageiroViagem passageiroTrips) {
        this.passageiroTrips = passageiroTrips;
    }

    public List<HistoricoDto> getPassageiroViagem() {
        return passageiroViagem;
    }

    public void setPassageiroViagem(List<HistoricoDto> passageiroViagem) {
        this.passageiroViagem = passageiroViagem;
    }

}
