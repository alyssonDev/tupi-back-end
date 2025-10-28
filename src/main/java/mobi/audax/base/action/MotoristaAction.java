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
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import mobi.audax.base.bean.Documento;
import mobi.audax.base.bean.DocumentoComentarios;
import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bo.IDocumentoBo;
import mobi.audax.base.bo.IDocumentoComentarioBo;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.bo.IRotaBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.dto.RotaDto;
import mobi.audax.base.util.Consulta;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;
import org.apache.commons.lang3.SerializationUtils;
import org.springframework.stereotype.Component;

/**
 *
 * @author links
 */
@Component
public class MotoristaAction extends GenericAction {

    private RotaDto passadasNaViagem;
    private Viagem viagem;
    private Rota rota;
    private Motorista motorista;
    private Documento documento;
    private List<Motorista> motoristas;
    private List<Motorista> motoristasSolicitantes;
    private List<Motorista> motoristaAprovado;
    private List<DocumentoComentarios> documentoComentario;
    private int qtd;

    @Autowired
    private IMotoristaBo motoristaBo;
    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IRotaBo rotaBo;
    @Autowired
    private IDocumentoBo documentoBo;
    @Autowired
    private IDocumentoComentarioBo documentoComentarioBo;
    

    @Action(value = "prepareMotorista",
            interceptorRefs = {
                @InterceptorRef(value = "basicStack")},
            results = {
                @Result(name = ERROR, location = "/app/notify/"),
                @Result(name = SUCCESS, location = "/app/motorista/formulario.jsp")
            })
    public String preparar() {
        try {
            isLogged(request);
            if (this.motorista != null && this.motorista.getId() != null) {
                this.motorista = this.motoristaBo.load(this.motorista.getId());
                this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
                this.motorista.addDocumento(motorista.getPessoa().getFotoPerfil());
                this.motorista.addDocumento(motorista.getVeiculo().getFileFotoVeiculo());
                
                this.qtd = motoristaBo.quantidadeHistoricoViagem(motorista.getId());

                this.documentoComentario = documentoComentarioBo.comentariosDocumentos(motorista.getId());

            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "prepareMotoristaSolicitante", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = ERROR, location = "/app/notify/"),
        @Result(name = SUCCESS, location = "/app/motorista/formularioMotoristasSolicitantes.jsp")})
    public String prepararNovaSolicitacao() {
        try {
            isLogged(request);
            if (this.motorista != null && this.motorista.getId() != null) {
                this.motorista = this.motoristaBo.load(this.motorista.getId());
                this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
                documentoComentario = documentoComentarioBo.comentariosDocumentos(motorista.getId());
            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;

        }
    }

    @Action(value = "mostrarMapa", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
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

    @Action(value = "persistMotorista", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, location = "/app/notify/"),
        @Result(name = ERROR, location = "/app/notify/")})
    public String persist() {
        try {
            isLogged(request);
            this.motorista = motoristaBo.load(motorista.getId());
            this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
            this.motorista.setRotas(this.rotaBo.listByMotorista(motorista.getId()));
            this.motorista.setDateAceito(getCurrentDate());
            this.motoristaBo.persist(motorista);
            addActionMessage("Registro salvo com sucesso.");
            setRedirectURL("listMotorista");
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro ao processar o registro [persist]. Causa: " + e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }

    @Action(value = "deleteMotorista", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, location = "/app/notify/")})
    public String delete() {
        try {
            isLogged(request);
            motoristaBo.delete(motorista.getId());
            addActionMessage("Registro deletado com sucesso.");
            setRedirectURL("listMotorista");
        } catch (DataIntegrityViolationException e) {
            e.printStackTrace();
            addActionError(
                    "Erro de violação de segurança.<br/>Você não pode excluir esse registro pois ele já está sendo utilizado e/ou atrelado GenerateSwagger outro registro do banco de dados.");
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
        }
        return SUCCESS;
    }

    @Action(value = "listMotorista", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = ERROR, location = "/app/notify/"),
        @Result(name = SUCCESS, location = "/app/motorista/")})
    public String list() {
        try {
            isLogged(request);
            if (getConsulta() == null) {
                var field = (String) getCamposConsultaEnum().get(0).getKey();
                setConsulta(new Consulta(field));
            }
            motoristasSolicitantes = motoristaBo.listSolicitante(SerializationUtils.clone(getConsulta()));
            motoristaAprovado = motoristaBo.listAprovado(SerializationUtils.clone(getConsulta()));
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "persistMotoristaJSON", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, type = "json")})
    public String persistVeiculoJSON() {
        try {
            System.out.println(request.getParameter("documento.id"));
            System.out.println(request.getParameter("caminho"));

            if (request.getParameter("documento.id") != null && request.getParameter("documento.id").length() > 0) {
                this.motorista = this.motoristaBo.load(Long.valueOf(request.getParameter("motorista.id")));
                this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
                Documento documento = documentoBo.load(Long.valueOf(request.getParameter("documento.id")));
                documento.setAprovado(Boolean.valueOf(request.getParameter("aprovado")));
                documentoBo.persist(documento);

                JSONObject jsonOb = new JSONObject();
                jsonOb.put("documentoid", documento.getId());
                jsonOb.put("caminho", documento.getCaminho());

                if (documentoBo.todosAprovados(motorista.getId())) {
                    jsonOb.put("liberado", true);
                    motorista.setDateAceito(getCurrentDate());
                    motoristaBo.persist(motorista);
                } else {
                    jsonOb.put("liberado", false);
                    motorista.setDateAceito(null);
                    motoristaBo.persist(motorista);
                }

                HttpServletResponse response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(jsonOb.toString());

                System.out.println(request.getParameter("caminho"));

                return null;
            }

//			HttpServletResponse response = ServletActionContext.getResponse();
//			response.setContentType("application/json");
            jsonReturn = new JsonReturn(false);
            return "success";

        } catch (Exception e) {
            addActionError("Erro ao processar RotaPassageiroRestful informaÃ§Ã£o. Erro: " + e.getMessage());
            e.printStackTrace();
            jsonReturn = new JsonReturn(false);
            return "success";
        }
    }

    @Action(value = "persistComentarioJSON", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, type = "json")})
    public String persistComentarioJSON() {
        try {
            System.out.println(request.getParameter("documento.id"));
            System.out.println(request.getParameter("comentario"));

            if (request.getParameter("documento.id") != null && request.getParameter("documento.id").length() > 0) {
                this.motorista = this.motoristaBo.load(Long.valueOf(request.getParameter("motorista.id")));
                this.motorista.setDocumento(documentoBo.loadByMotorista(motorista.getId()));
                Documento documento = documentoBo.load(Long.valueOf(request.getParameter("documento.id")));

                DocumentoComentarios comentario = new DocumentoComentarios();//Insert into documentocomenraio value();
                comentario.setComentario(request.getParameter("comentario"));//Insert into documentocomenraio(comentario) value(?);
                comentario.setCreated_at(getCurrentDate());
                comentario.setDocumento(documento);

                comentario = documentoComentarioBo.persist(comentario);

                documento.setAprovado(Boolean.valueOf(request.getParameter("aprovado")));
                documentoBo.persist(documento);

                JSONObject jsonOb = new JSONObject();
                jsonOb.put("documentoid", documento.getId());
                jsonOb.put("comentario", comentario.getId());
                jsonOb.put("caminho", documento.getCaminho());

                System.out.println(request.getParameter("documento.id"));

                if (documentoBo.todosAprovados(motorista.getId())) {
                    jsonOb.put("liberado", true);
                    motorista.setDateAceito(getCurrentDate());
                    motoristaBo.persist(motorista);
                } else {
                    jsonOb.put("liberado", false);
                    motorista.setDateAceito(null);
                    motoristaBo.persist(motorista);

                    System.out.println(request.getParameter("documento.id"));

                }

                HttpServletResponse response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(jsonOb.toString());

                System.out.println(request.getParameter("caminho"));

                return null;
            }

//			HttpServletResponse response = ServletActionContext.getResponse();
//			response.setContentType("application/json");
            jsonReturn = new JsonReturn(false);
            return "success";

        } catch (Exception e) {
            addActionError("Erro ao processar RotaPassageiroRestful informaÃ§Ã£o. Erro: " + e.getMessage());
            e.printStackTrace();
            jsonReturn = new JsonReturn(false);
            return "success";
        }
    }

    @Action(value = "listDocumentosJSON", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, type = "json")})
    public String listDocumentosJSON() {
        try {
            if (request.getParameter("limite") != null && request.getParameter("paginacao") != null) {
                System.out.println(request.getParameter("limite"));
                System.out.println(request.getParameter("paginacao"));

                int limite = Integer.valueOf(request.getParameter("limite"));
                int paginacao = Integer.valueOf(request.getParameter("paginacao"));
                Long id = Long.valueOf(request.getParameter("idMoto"));
                System.out.println(getLogged().getId());
                JSONObject documentos = documentoBo.listPaginacao(limite, paginacao, id);

                System.out.println(request.getParameter("limite"));
                System.out.println(request.getParameter("paginacao"));

                HttpServletResponse response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(documentos.toString());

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

    @Action(value = "listHistoricosJSON", interceptorRefs = {
        @InterceptorRef(value = "basicStack")}, results = {
        @Result(name = SUCCESS, type = "json")})
    public String listHistoricoJSON() {
        try {
            if (request.getParameter("limite") != null && request.getParameter("paginacao") != null) {

                int limite = Integer.valueOf(request.getParameter("limite"));
                int paginacao = Integer.valueOf(request.getParameter("paginacao"));
                Long id = Long.valueOf(request.getParameter("idMoto"));

                JSONArray historicos = motoristaBo.listPaginacao(limite, paginacao, id);

                HttpServletResponse response = ServletActionContext.getResponse();
                response.setContentType("application/json");
                response.getWriter().write(historicos.toString());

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

    public void setMotorista(Motorista Motorista) {
        this.motorista = Motorista;
    }

    public List<Motorista> getMotoristas() {
        return motoristas;
    }

    public void setMotoristas(List<Motorista> usuarios) {
        this.motoristas = usuarios;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        List<Keys> list = new ArrayList<>();
        list.add(new Keys("email", "E-mail"));

        return list;
    }

    public Viagem getViagem() {
        return viagem;
    }

    public void setViagem(Viagem viagem) {
        this.viagem = viagem;
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu(Motorista.class.getSimpleName());
    }

    public int getQtd() {
        return qtd;
    }

    public void setQtd(int qtd) {
        this.qtd = qtd;
    }

    public RotaDto getPassadasNaViagem() {
        return passadasNaViagem;
    }

    public void setPassadasNaViagem(RotaDto passadasNaViagem) {
        this.passadasNaViagem = passadasNaViagem;
    }

    public Rota getRota() {
        return rota;
    }

    public void setRota(Rota rota) {
        this.rota = rota;
    }

    @Override
    public void setServletRequest(HttpServletRequest hsr) {
        GenericAction.request = hsr;
    }

    @Override
    public void setServletResponse(HttpServletResponse hsr) {
        GenericAction.response = hsr;
    }

    public List<Motorista> getMotoristasSolicitantes() {
        return motoristasSolicitantes;
    }

    public void setMotoristasSolicitantes(List<Motorista> motoristasSolicitantes) {
        this.motoristasSolicitantes = motoristasSolicitantes;
    }

    public List<Motorista> getMotoristaAprovado() {
        return motoristaAprovado;
    }

    public void setMotoristaAprovado(List<Motorista> motoristaAprovado) {
        this.motoristaAprovado = motoristaAprovado;
    }

    public Documento getDocumento() {
        return documento;
    }

    public void setDocumento(Documento documento) {
        this.documento = documento;
    }

    public List<DocumentoComentarios> getDocumentoComentario() {
        return documentoComentario;
    }

    public void setDocumentoComentario(List<DocumentoComentarios> documentoComentario) {
        this.documentoComentario = documentoComentario;
    }

}
