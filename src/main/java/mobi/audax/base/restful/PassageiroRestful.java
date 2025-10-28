package mobi.audax.base.restful;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import mobi.audax.base.bean.Cartao;

import mobi.audax.base.exception.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.bo.ICartaoBo;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.dto.MensagemDto;
import mobi.audax.base.dto.passageiro.PassageiroDto;
import mobi.audax.base.dto.passageiro.PassageiroUpdate;

@Component
@Path("/passageiro")
public class PassageiroRestful {

    @Autowired
    private IPassageiroBo iPassageiroBo;
    @Autowired
    private ICartaoBo iCartaoBo;

    
    @Autowired
    private ModelMapper modelMapper;
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(PassageiroDto passageiroDto) {
        try {
        	var passageiro = modelMapper.map(passageiroDto, Passageiro.class);
            this.iPassageiroBo.create(passageiro);
            return Response.status(Response.Status.CREATED).build();
        } catch (DuplicateConstraintViolationException e) {
            e.printStackTrace();
            return Response.status(Response.Status.CONFLICT).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }

    @Path("/listarPassageiro")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response list() {
        try {
        	var list = this.iPassageiroBo.listall();
            return Response.ok(list).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(PassageiroUpdate passageiro) {
        try {
            var entity = this.iPassageiroBo.update(passageiro);
            return Response.ok(entity).build();
        } catch (EntityNotFoundException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Path("paymentMethod/{id}/{hash}")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response paymentUpdate(@PathParam("id") Long id, @PathParam("hash") String hash, Cartao cartao) {
        try {
            this.iCartaoBo.updateOrThrow(id, hash, cartao);
            return Response.ok().build();
        } catch (LoginExpiradoException e) {
            return Response.status(Response.Status.FORBIDDEN).build(); // 403 login expirado
        } catch (EntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build(); // 404 cartão não encontrado
        } catch (AccessDeniedException e) {
            return Response.status(Response.Status.CONFLICT).build(); // 409 o cartão não é do passageiro
        } catch (CriptoException e) {
            return Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE).build(); // 415 criptografia inválida
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
    


}
