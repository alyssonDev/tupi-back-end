/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bo.IMotoristaBo;
import mobi.audax.base.exception.AccessDeniedException;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.exception.SenhaException;

/**
 *
 * @author links
 */
@Component
@Path("/motorista/autenticacao")
public class MotoristaAutenticacaoRestful {

    @Autowired
    private IMotoristaBo motoristaBo;

    @Path("login")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Motorista motorista) {
        try {
            var entity = this.motoristaBo.login(motorista.getEmail(), motorista.getSenha(), motorista.getPushId());
            if (entity != null) {
                entity.getMotorista().setRotas(null);
            }
            return Response.ok(entity).build();
        } catch (LoginException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        } catch (AccessDeniedException e) {
            return Response.status(Response.Status.FORBIDDEN).build();
        } catch (SenhaException e) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

    @Path("refreshToken")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response refreshToken(Motorista motorista) {
        try {
            var entity = this.motoristaBo.refreshJwt(motorista.getHash());
            if (entity != null) {
                entity.setRotas(null);
            }
            return Response.status(Response.Status.CREATED).entity(entity).build();
        } catch (LoginExpiradoException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

    @Path("recuperar/senha/{email}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response recuperarSenha(@PathParam("email") String email) {
        try {
            this.motoristaBo.recuperarSenha(email);
            return Response.ok().build();
        } catch (LoginException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

}
