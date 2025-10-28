package mobi.audax.base.action;

import lombok.AccessLevel;
import lombok.Getter;
import mobi.audax.base.bean.PrecoBase;
import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bo.IPrecoBaseBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.dto.dashboard.GanhoMotorista;
import mobi.audax.base.dto.dashboard.Pagamentos;
import mobi.audax.base.util.JsonReturn;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author links
 */
@Getter
@Component
public class PagamentoAction extends GenericAction {

    private PrecoBase precoBase;
    private Pagamentos pagamentos;
    @Autowired
    @Getter(AccessLevel.NONE)
    private IPrecoBaseBo iPrecoBaseBo;
    @Autowired
    @Getter(AccessLevel.NONE)
    private IViagemBo iViagemBo;

    @Action(value = "listPagamentos",
            interceptorRefs = {@InterceptorRef(value = "basicStack")},
            results = {
                    @Result(name = ERROR, location = "/app/notify/"),
                    @Result(name = SUCCESS, location = "/app/pagamento/")
            })
    public String list() {
        try {
            isLogged(request);
            var start = Calendar.getInstance();
            start.set(Calendar.DAY_OF_MONTH, 1);

            var end = Calendar.getInstance();
            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));

            this.precoBase = this.iPrecoBaseBo.getLast();
            var viagens = this.iViagemBo.concluidas(start.getTime(), end.getTime());

            var valores = viagens.stream().map(viagem -> viagem.getFinanceiro().getValor()).reduce(BigDecimal.ZERO, BigDecimal::add);
            var passagens = viagens.stream().mapToInt(viagem -> viagem.getFinanceiro().getPassagens()).sum();
            var drivers = viagens.stream().map(Viagem::getMotorista).collect(Collectors.toSet());

            var ganhos = new ArrayList<GanhoMotorista>();
            drivers.forEach(motorista -> {
                var filtered = viagens.stream().filter(viagem -> Objects.equals(viagem.getMotorista().getId(), motorista.getId())).collect(Collectors.toList());
                var values = filtered.stream().map(viagem -> viagem.getFinanceiro().getValor()).reduce(BigDecimal.ZERO, BigDecimal::add);

                ganhos.add(
                        GanhoMotorista.builder()
                                .motorista(motorista)
                                .ganhos(values)
                                .build()
                );
            });
            ganhos.stream().sorted(Comparator.comparing(GanhoMotorista::getGanhos));

            pagamentos = Pagamentos.builder()
                    .motoristas(drivers.size())
                    .valores(valores)
                    .passagens(passagens)
                    .viagens(viagens.size())
                    .ganhosMotoristas(ganhos)
                    .build();



            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu("Pagamento");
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
