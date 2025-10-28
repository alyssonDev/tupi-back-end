package mobi.audax.base.restful;

import mobi.audax.base.api.storage.StorageUtils;
import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Veiculo;
import mobi.audax.base.bo.*;
import mobi.audax.base.dto.MensagemDto;
import mobi.audax.base.dto.MotoristaDto;
import mobi.audax.base.dto.MotoristaUpdateDto;
import mobi.audax.base.exception.DuplicateConstraintViolationException;
import mobi.audax.base.exception.EntityNotFoundException;
import org.apache.commons.lang3.StringUtils;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Component
@Path("/motorista")
public class MotoristaRestful {

    @Autowired
    private IMotoristaBo motoristaBo;
    @Autowired
    private IPessoaBo pessoaBo;
    @Autowired
    private IEnderecoBo enderecoBo;
    @Autowired
    private IVeiculoBo veiculoBo;
    @Autowired
    private IDocumentoBo documentoBo;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(Motorista motorista) {
        try {
            this.motoristaBo.create(motorista);
            return Response.status(Response.Status.CREATED).build();
        } catch (DuplicateConstraintViolationException e) {
            return Response.status(Response.Status.CONFLICT).build();
        } catch (NullPointerException e) {
            e.printStackTrace();
            return Response.status(Response.Status.EXPECTATION_FAILED).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @Path("/atualizar/veiculo/{id}")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateVeiculo(@PathParam("id") Long id, Veiculo veiculo) {
        try {
            this.veiculoBo.update(id, veiculo);
            return Response.ok().build();
        } catch (EntityNotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }
    

    @Path("/atualizar")
    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response update(MotoristaUpdateDto motorista) {
        try {
            var entity = this.motoristaBo.load(motorista.getId());
            if (entity != null) {
                if (StringUtils.isNotBlank(motorista.getSenha())) {
                    entity.setSenha(BCrypt.hashpw(motorista.getSenha(), BCrypt.gensalt()));
                }
                entity.setEmail(motorista.getEmail());

                var ftb64 = motorista.getFoto();
                if (StringUtils.isNotBlank(ftb64) && !ftb64.startsWith("http")) {
                    var su = new StorageUtils();
                    var path = su.storage(ftb64, ".jpg");

                    entity.getPessoa().getFotoPerfil().setNome("fotoperfil");
                    entity.getPessoa().getFotoPerfil().setCaminho(path);
                    entity.getPessoa().setFotoPerfil(documentoBo.persist(entity.getPessoa().getFotoPerfil()));
                }
                entity.getPessoa().setNome(motorista.getNome());
                entity.getPessoa().setCelular(motorista.getCelular());
                entity.setPessoa(pessoaBo.persist(entity.getPessoa()));

                motoristaBo.persist(entity);
            } else {
                return Response.status(Response.Status.PRECONDITION_FAILED).entity(new MensagemDto("Motorista não encontrado")).build();
            }
            return Response.ok().build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }

    }

}
