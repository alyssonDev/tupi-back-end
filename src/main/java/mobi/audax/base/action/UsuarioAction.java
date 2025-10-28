/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.action;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.config.SystemProperties;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import com.opensymphony.xwork2.ActionContext;

import mobi.audax.base.bean.Usuario;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.bo.IUsuarioBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.dto.dashboard.DashBoardDto;
import mobi.audax.base.enumeration.TipoUsuarioEnum;
import mobi.audax.base.exception.AccessDeniedException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.SenhaException;
import mobi.audax.base.util.Captcha;
import mobi.audax.base.util.Constants;
import mobi.audax.base.util.Consulta;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;
import org.springframework.stereotype.Component;

/**
 * @author links
 */
@Getter
@Setter
@Component
public class UsuarioAction extends GenericAction {

    private Usuario usuario;
    private DashBoardDto dashBoardDto;
    private List<Usuario> usuarios;
    @Autowired
    private IUsuarioBo iUsuarioBo;
    @Autowired
    private IMotoristaBo motoristaBo;
    @Autowired
    private SystemProperties systemProperties;
    @Autowired
    private IViagemBo iViagemBo;

    @Action(value = "resurrectLogin", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/home/login.jsp"),
            @Result(name = INPUT, location = "/app/home/login.jsp"),
            @Result(name = SUCCESS, type = "redirectAction", params = {"actionName", "listUsuario"})})
    public String resurrectLogin() {
        try {
            var hash = testarCookie();
            if (hash == null) {
                return INPUT;
            } else {
                usuario = iUsuarioBo.byHash(hash);
                if (usuario == null) {
                    return INPUT;
                }
                var session = ActionContext.getContext().getSession();
                session.put("logged", usuario);

                return SUCCESS;
            }
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro ao tentar logar. " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "prepareUsuario", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/usuario/formulario.jsp")})
    public String preparar() {
        try {
            isLogged(request);
            if (this.usuario != null && this.usuario.getId() != null) {
                this.usuario = this.iUsuarioBo.load(this.usuario.getId());
            }

            return SUCCESS;
        } catch (Exception e) {
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "persistUsuario", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = SUCCESS, location = "/app/notify/"),
            @Result(name = ERROR, location = "/app/notify/")})
    public String persist() {
        try {
            isLogged(request);
            usuario.setSenha(BCrypt.hashpw(usuario.getSenha(), BCrypt.gensalt()));
            this.iUsuarioBo.persist(usuario);

            addActionMessage("Registro salvo com sucesso.");
            setRedirectURL("listUsuario");
        } catch (Exception e) {

            e.printStackTrace();
            addActionError("Erro ao processar o registro [persist]. Causa: " + e.getMessage());
            return ERROR;
        }
        return SUCCESS;
    }

    @Action(value = "deleteUsuario", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = SUCCESS, location = "/app/notify/")})
    public String delete() {
        try {
            isLogged(request);
            iUsuarioBo.delete(usuario.getId());
            addActionMessage("Registro deletado com sucesso.");
            setRedirectURL("listUsuario");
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

    @Action(value = "listUsuario", interceptorRefs = {
            @InterceptorRef(value = "basicStack")
    }, results = {
            @Result(name = ERROR, location = "/app/notify/"),
            @Result(name = SUCCESS, location = "/app/usuario/")
    })
    public String list() {
        try {
            isLogged(request);
            if (getConsulta() == null) {
                var field = (String) getCamposConsultaEnum().get(0).getKey();
                setConsulta(new Consulta(field));
            }
            var consulta = getConsulta();
            consulta.addOrder(Order.asc("nome"));
            usuarios = iUsuarioBo.list(consulta);
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "login", interceptorRefs = {
            @InterceptorRef(value = "token"),
            @InterceptorRef(value = "basicStack")
    }, results = {
            @Result(name = ERROR, location = "/app/home/login.jsp"),
            @Result(name = SUCCESS, type = "redirectAction", params = {"actionName", "cadastraveis"}),
            @Result(name = "invalid.token", location = "/app/home/login.jsp")
    })
    public String login() {
        var session = ActionContext.getContext().getSession();
        try {
            this.iViagemBo.viagemAtualDoMotorsita(1L);

            if (session.get("tentativa") != null && ((Integer) session.get("tentativa") >= 3)) {
                if (!Captcha.solveCaptcha(request, systemProperties)) {
                    addFieldError("captcha", "Captcha inválido!");
                    return ERROR;
                }
            }
            usuario = iUsuarioBo.login(usuario.getEmail(), usuario.getSenha());
            if (usuario == null) {
                throw new AccessDeniedException();
            }

            session.put("logged", this.usuario);
            if (request.getParameter("keepConnect") != null) {
                if (request.getParameter("keepConnect").equals("true")) {
                    var biscoito = new Cookie("uid", usuario.getHash());
                    biscoito.setPath("/");
                    biscoito.setMaxAge(60 * 60 * 24 * 14);
                    biscoito.setHttpOnly(true);
                    response.addCookie(biscoito);
                }
            } else {
                var biscoitos = request.getCookies();
                if (biscoitos != null) {
                    for (var wafe : biscoitos) {
                        wafe.setPath("/");
                        if (wafe.getName().equals("uid")) {
                            wafe.setMaxAge(0);
                            response.addCookie(wafe);
                        }
                    }
                }
            }

            return SUCCESS;
        } catch (LoginException | SenhaException e) {
            var tentativas = 1;
            if (session.get("tentativa") != null) {
                tentativas = (Integer) session.get("tentativa");
                tentativas++;
            }
            session.put("tentativa", tentativas);

            addActionError("Erro ao tentar logar. " + e.getMessage());
            return ERROR;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro ao tentar logar. " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "logout", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = SUCCESS, location = "/app/home/login.jsp")})
    public String logout() {
        try {
            var entity = this.iUsuarioBo.load(getLogged().getId());
            entity.setHash(null);
            this.iUsuarioBo.persist(entity);
        } catch (Exception e) {
            System.out.println("Erro ao tentar apagar o HASH do usuário que foi deslogado");
        }

        var session = ActionContext.getContext().getSession();
        session.remove("logged");

        var biscoitos = request.getCookies();
        if (biscoitos != null) {
            for (var wafe : biscoitos) {
                wafe.setPath("/");
                if (wafe.getName().equals("uid")) {
                    wafe.setMaxAge(0);
                    response.addCookie(wafe);
                }
            }
        }

        return SUCCESS;
    }

    @Action(value = "searchUsuario", interceptorRefs = {
            @InterceptorRef(value = "basicStack")}, results = {
            @Result(name = SUCCESS, type = "json")})
    public String search() {
        try {
            isLogged(request);
            if (getConsulta() == null) {
                String field = (String) getCamposConsultaEnum().get(0).getKey();
                setConsulta(new Consulta(field));
            }
            var query = request.getParameter("query");
            var consulta = getConsulta();
            consulta.setCampo(null);
            consulta.addCriterion(Restrictions.or(Restrictions.ilike("nome", query, MatchMode.ANYWHERE),
                    Restrictions.ilike("email", query, MatchMode.ANYWHERE)));
            consulta.addOrder(Order.asc("nome"));
            usuarios = iUsuarioBo.list(consulta);
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
        }
        return SUCCESS;
    }

    @Action(value = "cadastraveis", interceptorRefs = {
            @InterceptorRef("basicStack")}, results = {
            @Result(name = {"error"}, location = "/app/notify/"),
            @Result(name = {"success"}, location = "/app/layout/fragment/cadastraveis.jsp")})
    public String carregarCadastraveis() {
        try {
            isLogged(request);
            return "success";
        } catch (Exception e) {
            addActionError("Erro ao processar RotaPassageiroRestful informação. Erro: " + e.getMessage());
            e.printStackTrace();
            return "error";
        }
    }

    @Action(value = "dashboard", interceptorRefs = {
            @InterceptorRef("basicStack")}, results = {
            @Result(name = {"error"}, location = "/app/notify/"),
            @Result(name = {"success"}, location = "/app/dashboard/dashboard.jsp")})
    public String dashboard() {
        try {
            dashBoardDto = motoristaBo.carregarDash();
            isLogged(request);
            setUserMenu("Painel");
            return "success";
        } catch (Exception e) {
            addActionError("Erro ao processar RotaPassageiroRestful informação. Erro: " + e.getMessage());
            e.printStackTrace();
            return "error";
        }
    }

    @JSON(serialize = false)
    public Usuario getUsuario() {
        return usuario;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        var list = new ArrayList<Keys>();
        list.add(new Keys("nome", "Nome"));
        list.add(new Keys("email", "E-mail"));
        return list;
    }

    @JSON(serialize = false)
    public List getTipoUsuarioEnum() {
        return Arrays.asList(TipoUsuarioEnum.values());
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
