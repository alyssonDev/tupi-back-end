package mobi.audax.base.restful;

import mobi.audax.base.bo.*;
import mobi.audax.base.dto.FinalizarViagemPassageiroDto;
import mobi.audax.base.dto.MensagemDto;
import mobi.audax.base.dto.passageiro.rota.LocalNomeDto;
import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;
import mobi.audax.base.dto.viagem.PosicaoViagemDto;
import mobi.audax.base.dto.viagem.ViagemPassageiroDto;
import mobi.audax.base.exception.*;
import mobi.audax.base.facada.ViagemFacada;
import mobi.audax.base.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import javax.servlet.ServletContext;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Component
@Path("/rota/passageiro")
public class RotaPassageiroRestful {

    @Autowired
    private IRotaBo rotaBo;
    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IParadaBo paradaBo;
    @Autowired
    private ViagemFacada viagemFacada;
    @Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IPassageiroViagemBo passageiroViagemBo;
    @Autowired
    private IPrecoBaseBo precoBaseBo;

    @Path("/paradas/proximas/{latitude}/{longitude}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response paradasProximas(@PathParam("latitude") double latitude, @PathParam("longitude") double longitude) {
        try {
            var rotas = paradaBo.listViagensAtivasProximas(latitude, longitude);
            if (rotas.isEmpty()) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }
            return Response.ok(rotas).build();
        } catch (ViagemFaltanteException e) {
//            LogUtil.out(e, getClass());
            return Response.status(Response.Status.NO_CONTENT).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Path("/paradas/destino")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response listParadasPosicao(LocalNomeDto localNomeDto) {
        try {
            var rotas = paradaBo.listViagensAtivasACaminho(localNomeDto);
            if (rotas.isEmpty()) {
                return Response.noContent().build();
            }
            viagemFacada.getValoresPassagens(rotas);
            return Response.ok(rotas).build();
        } catch (InformacaoFaltanteException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.EXPECTATION_FAILED).entity(new MensagemDto(e.getMessage())).build();
        } catch (ViagemFaltanteException | ParadaFaltanteException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.NO_CONTENT).entity(new MensagemDto(e.getMessage())).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/confirmarViagem")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response confirmarViagem(@Context ServletContext context, PassageiroConfirmarViagemDto confirmarViagemDto) {
        try {
            var rota = this.passageiroViagemBo.confirmarViagem(context, confirmarViagemDto);
            if (rota == null) {
                return Response.status(Response.Status.NO_CONTENT).build();
            } else {
                return Response.ok(rota).build();
            }
         } catch (PaymentRefusedException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.PAYMENT_REQUIRED).build();
        } catch (EntityNotFoundException | RouteNotFoundException | DataIntegrityViolationException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (CriptoException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    @Path("/tempoMotoristaParada")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response listParadasTempo(PosicaoViagemDto posicaoViagemDto) {
        try {
            if (!rotaBo.paradaNaViagem(viagemBo.rotaPorViagem(posicaoViagemDto.getViagem()).getId(), posicaoViagemDto.getParada())) {
                return Response.status(Response.Status.CONFLICT).entity(new MensagemDto("Parada informada não pertencente a essa rota")).build();
            }

            var entity = rotaBo.tempoAteParada(posicaoViagemDto);
            if (entity == null) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }

            var posicaoAtual = viagemBo.posicaoAtualMotorista(posicaoViagemDto.getViagem());
            entity.setCoordenadaDto(posicaoAtual);
            if (entity.getTempoMotoristaParada() == null) {
                entity.setTempoMotoristaParada(0);
            }
            return Response.ok(entity).build();
        } catch (RouteNotFoundException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.NOT_FOUND).entity(new MensagemDto("Viagem não existe ou já foi finalizada")).build();
        } catch (ParadaFaltanteException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.GONE).entity(new MensagemDto(e.getMessage())).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/precoBase")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response precosBase() {
        try {
            var entity = precoBaseBo.getLast();
            if (entity == null) {
                return Response.noContent().build();
            }
            return Response.ok(entity).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/viagensFrequentes/{idPassageiro}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response viagensFrequentes(@PathParam("idPassageiro") Long idPassageiro) {
        try {
            var entity = passageiroBo.viagensFrequentes(idPassageiro);
            if (entity.isEmpty()) {
                return Response.noContent().build();
            }
            return Response.ok(entity).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/historicoViagens")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response viagensFrequentes(@QueryParam("limite") int limite, @QueryParam("pagina") int pagina, @QueryParam("id_passageiro") int id_passageiro) {
        try {
            var historico = passageiroViagemBo.listHistoricoViagem(limite, pagina, id_passageiro);
            if (historico.isEmpty()) {
                return Response.noContent().build();
            }
            return Response.ok(historico).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor"))
                    .build();
        }

    }

    @Path("/cancelarViagem/{viagem}/{passageiro}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response cancelarViagem(@PathParam("viagem") int viagem, @PathParam("passageiro") int passageiro) {
        try {
            passageiroViagemBo.cancelarAtual(viagem, passageiro);
            return Response.ok().build();
        } catch (PassageiroSemViagemException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.CONFLICT).entity(new MensagemDto(e.getMessage())).build();
        } catch (CancelamentoNaoAutorizadoException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.NOT_MODIFIED).entity(new MensagemDto(e.getMessage())).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }
    }

    @Path("/finalizar")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response finalizarViagem(FinalizarViagemPassageiroDto dto) {
        try {
            passageiroViagemBo.finalizarViagem(dto.getViagem(), dto.getPassageiro(), dto.getParadaDesembarque());
            return Response.ok().build();
        } catch (PassageiroSemViagemException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.CONFLICT).entity(new MensagemDto(e.getMessage())).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

    @Path("/viagem/{id}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response rotaDaViagem(@PathParam("id") Long id) {
        try {
            var rota = viagemBo.rotaPorViagem(id);
            if (rota == null) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }
            return Response.ok(rota).build();
        } catch (RouteNotFoundException e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.NOT_FOUND).entity(new MensagemDto(e.getMessage())).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }
    }

    @Path("/ativa/{id}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response viagemAtiva(@PathParam("id") Long id) {
        try {
            var entity = passageiroViagemBo.minhaViagemAtualPassageiro(id);
            if (entity == null) {
                return Response.status(Response.Status.NO_CONTENT).build();
            }
            return Response.ok(ViagemPassageiroDto.convert(entity)).build();
        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }
    }

}
