/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.action;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.json.annotations.JSON;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import mobi.audax.base.bean.Historico;
import mobi.audax.base.bean.Parada;
import mobi.audax.base.bean.Rota;
import mobi.audax.base.bo.IRotaBo;
import mobi.audax.base.commons.GenericAction;
import mobi.audax.base.coordenada.Coordenada;
import mobi.audax.base.dto.rota.CoordenadaDto;
import mobi.audax.base.exception.RotaEmUsoException;
import mobi.audax.base.util.Consulta;
import mobi.audax.base.util.JsonReturn;
import mobi.audax.base.util.helper.Keys;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Component;


/**
 * @author links
 */
@Getter
@Setter
@Component
public class RotaAction extends GenericAction {

    private Rota rota;
    private List<Rota> rotas;
    private List<CoordenadaDto> coordenadaDtos;
    private Historico historico;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Autowired
    private IRotaBo rotaBo;


    @Action(value = "prepareRota",
            interceptorRefs = {
                    @InterceptorRef(value = "basicStack")
            },
            results = {
                    @Result(name = ERROR, location = "/app/notify/"),
                    @Result(name = SUCCESS, location = "/app/rota/formulario.jsp")
            })
    public String preparar() {
        try {
            isLogged(request);
            if (this.rota != null && this.rota.getId() != null) {
                this.rota = this.rotaBo.load(this.rota.getId());
                rota.getParadas().forEach(parada -> {
                    parada.setLatitude(parada.getGeoPosicao().getX());
                    parada.setLongitude(parada.getGeoPosicao().getY());
                });
            }

            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError(" Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @Action(value = "persistRota",
            interceptorRefs = {
                    @InterceptorRef(value = "basicStack")
            },
            results = {
                    @Result(name = SUCCESS, location = "/app/notify/"),
                    @Result(name = ERROR, location = "/app/notify/")
            })
    public String persist() {
        try {
            isLogged(request);
            if (coordenadaDtos == null) {
                setRedirectURL("listRota");
            }
            var stops = coordenadaDtos.stream()
                    .map(coordenada ->
                            Parada.builder()
                                    .id(coordenada.getId())
                                    .geoPosicao(Coordenada.generatePointer(coordenada.getLatitude(), coordenada.getLongitude()))
                                    .nome(coordenada.getNome())
                                    .build()
                    )
                    .collect(Collectors.toList());

            rota.setParadas(stops);
            this.rotaBo.persist(rota);

            addActionMessage("Registro salvo com sucesso.");
            return SUCCESS;
        } catch (Exception e) {
            addActionError("Erro ao processar o registro [persist]. Causa: " + e.getMessage());
            e.printStackTrace();
            return ERROR;
        } finally {
            setRedirectURL("listRota");
        }
    }

    @Action(value = "deleteRota",
            interceptorRefs = {
                    @InterceptorRef(value = "basicStack")
            },
            results = {
                    @Result(name = SUCCESS, location = "/app/notify/")
            })
    public String delete() {
        try {
            isLogged(request);
            try {
                rotaBo.delete(rota.getId());
            } catch (DataIntegrityViolationException e) {
                rota = rotaBo.load(rota.getId());
                rota.setDeleted(true);
                rotaBo.persist(rota);
            }
            addActionMessage("Registro deletado com sucesso.");
            setRedirectURL("listRota");
        } catch (DataIntegrityViolationException e) {
            e.printStackTrace();
            addActionError("Erro de violação de segurança.<br/>Você não pode excluir esse registro pois ele já está sendo utilizado e/ou atrelado a outro registro do banco de dados.");
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
        }
        return SUCCESS;
    }

    @Action(value = "listRota",
            interceptorRefs = {
                    @InterceptorRef(value = "basicStack")
            },
            results = {
                    @Result(name = ERROR, location = "/app/notify/"),
                    @Result(name = SUCCESS, location = "/app/rota/")
            })
    public String list() {
        try {
            isLogged(request);
            if (getConsulta() == null) {
                var field = (String) getCamposConsultaEnum().get(0).getKey();
                setConsulta(new Consulta(field));
            }
            var consulta = getConsulta();
            consulta.addOrder(Order.asc("deleted"));
            consulta.addOrder(Order.asc("nome"));
            rotas = rotaBo.list(consulta);
            return SUCCESS;
        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Erro: " + e.getMessage());
            return ERROR;
        }
    }

    @JSON(serialize = false)
    public Rota getRota() {
        return rota;
    }

    @Override
    public JsonReturn getJsonReturn() {
        return super.getJsonReturn(); // To change body of generated methods, choose Tools | Templates.
    }

    @JSON(serialize = false)
    public List<Keys> getCamposConsultaEnum() {
        var list = new ArrayList<Keys>();
        list.add(new Keys("nome", "Nome"));
        list.add(new Keys("inicio", "Endereço do início da rota"));
        list.add(new Keys("fim", "Endereço do fim da rota"));
        return list;
    }

    @Override
    public void prepare() throws Exception {
        super.setUserMenu("Rota");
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
