package mobi.audax.base.action;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.bean.Parada;
import mobi.audax.base.bo.IParadaBo;
import mobi.audax.base.bo.IRotaBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.util.JsonReturn;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Getter
@Setter
@Component
public class ParadaAction extends GenericAction {

    private Parada parada;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IParadaBo iParadaBo;

    @Action(value = "deleteParada",
            interceptorRefs = {
                    @InterceptorRef(value = "basicStack")
            },
            results = {
                    @Result(name = SUCCESS, type = "json")
            })
    public String delete() {
        try {
            isLogged(request);

            var entity = iParadaBo.load(parada.getId());
            if (entity != null) {
                try {
                    iParadaBo.delete(parada.getId());
                } catch (Exception e) {
                    iParadaBo.softDelete(entity);
                }
            }
            jsonReturn = JsonReturn.builder()
                    .success(true)
                    .mensagem("Registro deletado com sucesso.")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println(e.getCause());
            jsonReturn = JsonReturn.builder()
                    .success(false)
                    .mensagem("Erro ao tentar excluir o registro. Causa: " + e.getMessage())
                    .build();
        }
        return SUCCESS;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn();
    }

    @Override
    public void prepare() throws Exception {

    }

    @Override
    public void setServletRequest(HttpServletRequest httpServletRequest) {
        GenericAction.request = httpServletRequest;
    }

    @Override
    public void setServletResponse(HttpServletResponse httpServletResponse) {
        GenericAction.response = httpServletResponse;
    }
}
