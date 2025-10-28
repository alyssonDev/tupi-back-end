/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mobi.audax.base.action;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.dto.PagbankCardEncrypt;
import mobi.audax.base.dto.UserResponse;
import mobi.audax.base.util.Constants;
import mobi.audax.base.util.Util;
import org.apache.commons.io.IOUtils;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 *
 * @author links
 */
@Getter
@Setter
@Component
public class WebAction extends GenericAction {

    private UserResponse user;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IPassageiroBo iPassageiroBo;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IMotoristaBo iMotoristaBo;

    @Action(value = "recovery",
            interceptorRefs = {
                @InterceptorRef(value = "basicStack")
            },
            results = {
                @Result(name = SUCCESS, location = "/web/recuperar/"),
                @Result(name = ERROR, location = "/web/notify/")
            }
    )
    public String recovery() {
        try {
            var token = request.getParameter("token");
            var jwt = Jwts.parserBuilder().setSigningKey(Constants.CHAVE).build().parseClaimsJws(token);
            var email = jwt.getBody().getSubject();
            var nome = jwt.getBody().getAudience();
            var id = Util.toLong(jwt.getBody().getId());

            var className = jwt.getBody().getIssuer();

            this.user = new UserResponse();
            this.user.setId(id);
            this.user.setEmail(email);
            this.user.setNome(nome);
            this.user.setToken(className);

            return SUCCESS;
        } catch (ExpiredJwtException e) {
            addActionError("Token expirado! Solicite um novo e-mail de alteração de senha.");
            return ERROR;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro ao tentar recuperar a sua senha. Causa: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "senhaUpdate",
            interceptorRefs = {
                @InterceptorRef(value = "basicStack")
            },
            results = {
                @Result(name = SUCCESS, location = "/web/notify/")
            }
    )
    public String senhaUpdate() {
        try {
            var id = Util.toLong(request.getParameter("id"));
            var senha = request.getParameter("senha");
            var className = request.getParameter("class");
            switch (className) {
                case "Passageiro" -> this.iPassageiroBo.updatePassword(id, senha);
                case "Motorista" -> this.iMotoristaBo.updatePassword(id, senha);
                default -> throw new Exception("Parâmetro inválido");
            }
            addActionMessage("Senha alterada com sucesso!");
            setRedirectURL("https://play.google.com/store/apps/dev?id=9117205727352262184");
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro ao tentar recuperar a sua senha. Causa: " + e.getMessage());
        }
        return SUCCESS;
    }

    @Override
    public void prepare() throws Exception {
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
