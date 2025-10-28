package mobi.audax.base.commons;

import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.Preparable;
import io.jsonwebtoken.Jwts;
import mobi.audax.base.bean.Usuario;
import mobi.audax.base.bo.IUsuarioBo;
import mobi.audax.base.enumeration.LimiteResultadoEnum;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.util.Constants;
import mobi.audax.base.util.Consulta;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.HttpHeaders;

import org.apache.commons.lang3.StringUtils;
import org.apache.struts2.convention.annotation.ParentPackage;
import org.apache.struts2.interceptor.ServletRequestAware;
import org.apache.struts2.interceptor.ServletResponseAware;
import org.apache.struts2.json.annotations.JSON;
import org.springframework.beans.factory.annotation.Autowired;

@ParentPackage("json-default")
public abstract class GenericAction extends ActionSupport implements Preparable, ServletRequestAware, ServletResponseAware {

    public JsonReturn jsonReturn;
    private String redirectURL;
    private String logger;
    private Consulta consulta;
    public static HttpServletRequest request;
    public static HttpServletResponse response;
    private static Usuario logged;

    private String userMenu;

    @Autowired
    private IUsuarioBo iUsuarioBo;

    public GenericAction() {
    }

    public void isLogged(HttpServletRequest request) throws LoginExpiradoException {
        logged = getLogged();
        if (logged == null) {

            boolean authorized = false;
            var authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (authorizationHeader != null) {
                try {
                    var token = authorizationHeader.substring("Bearer".length()).trim();
                    Jwts.parserBuilder()
                            .setSigningKey(Constants.CHAVE)
                            .build()
                            .parseClaimsJws(token);

                    var session = ActionContext.getContext().getSession();
                    session.put("authorized", true);
                    authorized = true;
                } catch (Exception e) {
                    throw new LoginExpiradoException();
                }
            }

            if (!authorized) {
                if (!tryResurrect()) {
                    throw new LoginExpiradoException();
                }
            }
        }
    }

    public Usuario getLogged() {
        var session = ActionContext.getContext().getSession();
        return logged = (Usuario) session.get("logged");
    }

    protected String testarCookie() {
        String hash = "";

        Cookie uid = null;
        Cookie biscoitos[] = request.getCookies();
        if (biscoitos != null) {
            for (Cookie biscoito : biscoitos) {
                if (biscoito.getName().equals("uid")) {
                    uid = biscoito;
                    break;
                }
            }
        }

        try {
            if (uid != null) {
                hash = uid.getValue();
            }
        } catch (Exception e) {
        }
        return hash;
    }

    private boolean tryResurrect() {
        String hash = testarCookie();
        if (StringUtils.isNotBlank(hash)) {
            try {
                Consulta entity = new Consulta();
                entity.setLimiteResultados(1);
                entity.setCampo("hash");
                entity.setValor(hash);
                List<Usuario> list = this.iUsuarioBo.list(entity);
                if (list != null && !list.isEmpty()) {
                    logged = list.get(0);
                }
                if (logged != null) {
                    Map session = ActionContext.getContext().getSession();
                    session.put("logged", logged);
                    return true;
                } else {
                    return false;
                }
            } catch (Exception e) {
                return false;
            }
        } else {
            return false;
        }
    }

    // ** Getters and setters
    @JSON(serialize = false)
    public List getLimiteResultadoEnum() {
        return Arrays.asList(LimiteResultadoEnum.values());
    }

    @JSON(serialize = false)
    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    @JSON(serialize = false)
    public String getRedirectURL() {
        return redirectURL;
    }

    public void setRedirectURL(String redirectURL) {
        this.redirectURL = redirectURL;
    }

    @JSON(serialize = false)
    public Date getCurrentDate() {
        return new Date();
    }

    @JSON(serialize = false)
    public String getUserMenu() {
        return userMenu;
    }

    public void setUserMenu(String userMenu) {
        this.userMenu = userMenu;
    }

    @JSON(serialize = false)
    public List getBooleanConditionEnum() {
        List<Keys> keys = new ArrayList<>();
        keys.add(new Keys("true", "Ativo"));
        keys.add(new Keys("false", "Desativo"));
        return keys;
    }

    public JsonReturn getJsonReturn() {
        return jsonReturn;
    }

    @JSON(serialize = false)
    public String getLogger() {
        return logger;
    }

    public void setLogger(String logger) {
        this.logger = logger;
    }

}
