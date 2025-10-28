package mobi.audax.base.restful.passageiro;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import mobi.audax.base.dto.MensagemDto;
import mobi.audax.base.exception.NotFoundException;
import mobi.audax.base.facada.OcorrenciaFacada;
import mobi.audax.base.restful.passageiro.dto.OcorrenciaPassageiroDto;

@Component
@Path("/ocorrencia/passageiro")
public class OcorrenciaPassageiroRestFull {

	@Autowired
	private OcorrenciaFacada ocorrenciaFacada;

	@Path("/abrir")
	@POST
	@Consumes(MediaType.APPLICATION_JSON)
	@Produces(MediaType.APPLICATION_JSON)
	public Response abrirOcorrencia(OcorrenciaPassageiroDto ocorrenciaDto) {
		try {

			ocorrenciaFacada.ocorrenciaViaPassageiro(ocorrenciaDto);

			return Response.status(Response.Status.CREATED).entity(new MensagemDto("Ocorrencia criada")).build();
		} catch (NotFoundException e) {
			return Response.status(Response.Status.NOT_FOUND).entity(new MensagemDto(e.getMessage())).build();
		} catch (NullPointerException e) {
			e.printStackTrace();
			return Response.status(Response.Status.BAD_REQUEST).entity(new MensagemDto("Campo enviado como null"))
					.build();
		} catch (Exception e) {
			e.printStackTrace();
			return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor"))
					.build();
		}

	}
}
