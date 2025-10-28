package mobi.audax.base.restful.motorista;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import mobi.audax.base.exception.NotFoundException;
import mobi.audax.base.facada.OcorrenciaFacada;
import mobi.audax.base.restful.motorista.dto.OcorrenciaMotoristaDto;

@Component
@Path("/ocorrencia/motorista")
public class OcorrenciaMotoristaRestFull {

    @Autowired
    private OcorrenciaFacada ocorrenciaFacada;

    @Path("/abrir")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response abrirOcorrencia(OcorrenciaMotoristaDto ocorrenciaDto) {
        try {
            ocorrenciaFacada.ocorrenciaViaMotorista(ocorrenciaDto);
            return Response.status(Response.Status.CREATED).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (NullPointerException e) {
            e.printStackTrace();
            return Response.status(Response.Status.BAD_REQUEST).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

    }
}
