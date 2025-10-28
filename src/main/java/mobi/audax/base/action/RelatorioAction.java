package mobi.audax.base.action;

import io.jsonwebtoken.Jwts;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.bo.IPrecoBaseBo;
import mobi.audax.base.bo.IViagemBo;

import mobi.audax.base.util.LogUtil;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import mobi.audax.base.bo.impl.RelatorioBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.util.Constants;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.Util;
import mobi.audax.base.util.helper.Keys;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 *
 * @author links
 */
@Getter
@Setter
@Component
public class RelatorioAction extends GenericAction {

    private Date inicio;
    private Date fim;

    private List<Motorista> motoristas;
    private Motorista motorista;
    private List<Viagem> viagens;
    private PrecoBase precoBase;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IViagemBo iViagemBo;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IMotoristaBo iMotoristaBo;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private RelatorioBo relatorioBo;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IPrecoBaseBo iPrecoBaseBo;

    @Action(value = "listRelatorios",
            interceptorRefs = {
                @InterceptorRef(value = "basicStack")},
            results = {
                @Result(name = ERROR, location = "/app/notify/"),
                @Result(name = SUCCESS, location = "/app/relatorio/")
            })
    public String list() {
        try {
            isLogged(request);
            this.motoristas = this.iMotoristaBo.aprovados();
            this.precoBase = this.iPrecoBaseBo.getLast();

            if (motorista != null && motorista.getId() != null) {
                this.motorista = this.iMotoristaBo.load(motorista.getId());
            } else {
                this.motorista = null;
            }
            this.viagens = this.iViagemBo.concluidasMotorista(motorista, getInicio(), getFim());
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "weeklyEarningsReport",
            interceptorRefs = {
                @InterceptorRef(value = "basicStack")},
            results = {
                @Result(name = SUCCESS, location = "/web/relatorio/financeiro.jsp")
            })
    public String weeklyEarnings() {
        try {
            var calendar = Calendar.getInstance();
            var week = request.getParameter("week");
            System.out.println("WEEK: " + week);
            if (StringUtils.isNotBlank(week)) {
                var ano = Integer.parseInt(week.substring(0, 4));
                var semana = Integer.parseInt(week.substring(6));

                calendar.set(Calendar.YEAR, ano);
                calendar.set(Calendar.WEEK_OF_YEAR, semana + 1);
            }

            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            this.setInicio(calendar.getTime());

            calendar.add(Calendar.DATE, +6);
            this.setFim(calendar.getTime());

            var token = request.getParameter("token");
            var jwt = Jwts.parserBuilder().setSigningKey(Constants.CHAVE).build().parseClaimsJws(token);
            var email = jwt.getBody().getSubject();
            var nome = jwt.getBody().getAudience();
            var id = Util.toLong(jwt.getBody().getId());

            this.precoBase = this.iPrecoBaseBo.getLast();
            this.motorista = this.iMotoristaBo.load(id);
            this.viagens = this.iViagemBo.concluidasMotorista(motorista, getInicio(), getFim());
            if (!this.viagens.isEmpty()) {
                for (var i = 0; i < 23; i++) {
                    this.viagens.add(this.viagens.get(0));
                }
            }

        } catch (Exception e) {
            LogUtil.out(e, getClass());
            addActionError("Erro: " + e.getMessage());
        }
        return SUCCESS;
    }

    public Date getInicio() {
        if (inicio == null) {
            var calendar = Calendar.getInstance();
            calendar.add(Calendar.DATE, -30);
            inicio = calendar.getTime();
        }
        return inicio;
    }

    public Date getFim() {
        if (fim == null) {
            fim = new Date();
        }
        return fim;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        return new ArrayList<>();
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu("Relatorio");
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
