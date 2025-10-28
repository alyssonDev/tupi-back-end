package mobi.audax.base.restful;

import mobi.audax.base.bean.Viagem;
import mobi.audax.base.bean.ViagemParada;
import mobi.audax.base.bo.*;
import mobi.audax.base.dto.FinalizarViagemDto;
import mobi.audax.base.dto.MensagemDto;
import mobi.audax.base.dto.ParadaPassageiroViagemDto;
import mobi.audax.base.dto.ViagemDto;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.EntityNotFoundException;
import mobi.audax.base.exception.PassageiroNoTransporteException;
import mobi.audax.base.exception.ViagemFaltanteException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Calendar;

@Component
@Path("/rota/motorista")
public class RotaMotoristaRestful {

    @Autowired
    private IRotaBo rotaBo;
    @Autowired
    private IMotoristaBo motoristaBo;
    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IPassageiroViagemBo passageiroViagemBo;
    @Autowired
    private IViagemParadaBo iViagemParadaBo;

    @Path("/rotasDoMotorista")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rotasDoMotorista(@QueryParam("id_motorista") int id_motorista) {
        try {
            var rotas = rotaBo.gerarRotasDto(rotaBo.listTodas());
            if (rotas.size() < 1) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }
            return Response.ok(rotas).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/disponiveis")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rotasDisponiveis() {
        try {
            var rotas = rotaBo.gerarRotasDto(rotaBo.listTodas());
            if (rotas.size() < 1) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }
            return Response.ok(rotas).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    @Path("/queroRota/{rota}/{motorista}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response queroRota(@PathParam("rota") int id_rota, @PathParam("motorista") int id_motorista) {
        try {
            rotaBo.queroRota(id_rota, id_motorista);
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (DuplicateConstraintViolationException e) {
            return Response.status(Response.Status.CONFLICT).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    @Path("/minhasRotas/{id}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response minhasRotas(@PathParam("id") Long id) {
        try {
            var rotas = rotaBo.gerarRotasDto(rotaBo.listByMotorista(id));
            if (rotas.isEmpty()) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }
            return Response.ok(rotas).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor"))
                    .build();
        }
    }

    @Path("/emViagem/{id}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response emViagem(@PathParam("id") Long id) {
        try {
            var viagem = viagemBo.load(id);
            if (viagem.isConcluido() || viagem.isConcluidoAntesDestino()) {
                return Response.noContent().build();
            } else {
                return Response.accepted().build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }
    }

    @Path("/iniciar")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response iniciarRota(ViagemDto viagemDto) {
        try {
            var viagem = viagemBo.iniciarViagem(viagemDto);
            if (viagem == null) {
                return Response.status(Response.Status.NO_CONTENT).build();
            } else {
                viagem.setMotorista(null);
                viagem.getRota().setParadas(null);
                viagem.getRota().setGeoFim(null);
                viagem.getRota().setGeoInicio(null);
            }
            return Response.status(Response.Status.CREATED).entity(viagem).build();
        } catch (IncorrectResultSizeDataAccessException | ViagemFaltanteException e) {
            e.printStackTrace();
            return Response.status(Response.Status.CONFLICT).entity(new MensagemDto(e.getMessage())).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/confirmarPassagemParada/{viagem}/{parada}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response passouNaParada(@PathParam("viagem") Long viagem, @PathParam("parada") Long parada) {
        try {
            System.out.println("viagem : "+ viagem + " --> stop: " + parada);
            var vp = iViagemParadaBo.getPorViagem(viagem, parada);
            if (vp != null) {
                if (vp.getDateMomentoPassagem() == null) {
                    vp.setDateMomentoPassagem(Calendar.getInstance().getTime());
                }
                iViagemParadaBo.passouNaParada(vp);
            }
            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Path("/atualizarPosicao")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response atualizarPosicao(ViagemDto viagemDto) {
        try {
            viagemBo.atualizarPosicao(viagemDto);
            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Path("/finalizarViagem")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response finalizarViagem(FinalizarViagemDto finalizarViagemDto) {
        try {
            viagemBo.finalizarViagem(finalizarViagemDto);
            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Path("/fimRota")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response fimRota(FinalizarViagemDto finalizarViagemDto) {
        try {
            viagemBo.fimRota(finalizarViagemDto);
            return Response.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Path("/confirmarPassageiros")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response confirmarPassageiros(ParadaPassageiroViagemDto ppvd) {
        try {
            passageiroViagemBo.confirmarPassageiros(ppvd);
            return Response.ok().build();
        } catch (EntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(new MensagemDto("Passageiro ou viagem não encontrada")).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    @Path("/forceFinalizarViagem/{id_motorista}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response finalizarViagem(@PathParam("id_motorista") Long id_motorista) {
        try {
            viagemBo.forceFinalizarViagem(id_motorista);
            return Response.ok().build();
       } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    @Path("/ganhos/{id_motorista}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response ganhos(@PathParam("id_motorista") Long id_motorista) {
        try {
            var ganhosMotorista = motoristaBo.ganhosMes(id_motorista);
            return Response.ok(ganhosMotorista).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor"))
                    .build();
        }

    }

    @Path("/passageiros/{viagem}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response passageiros(@PathParam("viagem") Long viagem) {
        try {
            var list = this.viagemBo.passageiros(viagem);
            return Response.ok(list).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
    
}
