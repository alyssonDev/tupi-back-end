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

import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.exception.LoginException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.exception.SenhaException;

/**
 *
 * @author links
 */
@Component
@Path("/passageiro/autenticacao")
public class PassageiroAutenticacaoRestful {

    @Autowired
    private IPassageiroBo passageiroBo;

    @Path("login")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(Passageiro passageiro) {
        try {
            var entity = this.passageiroBo.login(passageiro.getEmail(), passageiro.getSenha(), passageiro.getPushId());
            return Response.ok(entity).build();
        } catch (LoginException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        } catch (SenhaException e) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

    @Path("loginGoogle")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response loginGoogle(Passageiro passageiro) {
        try {
            var entity = this.passageiroBo.loginGoogle(passageiro.getFireBaseId(), passageiro.getPushId());
            return Response.ok(entity).build();
        } catch (LoginException e) {
            return Response.status(Response.Status.PRECONDITION_REQUIRED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

    @Path("refreshToken")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response refreshToken(Passageiro passageiro) {
        try {
            var entity = this.passageiroBo.refreshJwt(passageiro.getHash());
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
            this.passageiroBo.recuperarSenha(email);
            return Response.ok().build();
        } catch (LoginException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError().build();
        }
    }

}
