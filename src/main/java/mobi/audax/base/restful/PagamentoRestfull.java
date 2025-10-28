package mobi.audax.base.restful;

import mobi.audax.base.api.firebase.FCM;
import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bo.*;
import mobi.audax.base.bo.impl.PagamentoPagbankBo;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.*;
import mobi.audax.base.dto.pagbank.CobrancaPixInput;
import mobi.audax.base.dto.pagbank.CobrancaPagbank;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.exception.CriptoException;
import mobi.audax.base.exception.LoginExpiradoException;
import mobi.audax.base.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Component
@Path("/pagamento")
public class PagamentoRestfull {

    @Autowired
    private ICartaoBo iCartaoBo;
    @Autowired
    private IPassageiroBo passageiroBo;
    @Autowired
    private IPassagemBo passagemBo;
    @Autowired
    private PagamentoPagbankBo pagbankBo;
    @Autowired
    private IPassageiroViagemBo iPassageiroViagemBo;
    @Autowired
    private IViagemBo iViagemBo;
    @Autowired
    private SystemProperties systemProperties;


    @Path("/cartao/listarCartoes/{hash}")
    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response listPayments(@PathParam("hash") String hash) {
        try {
            var list = this.iCartaoBo.listAllByPassageiroHash(hash);
            return Response.ok(list).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(new MensagemDto("Erro no servidor")).build();
        }
    }

    @Path("/cartao/passageiro/{hash}")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response create(@PathParam("hash") String hash, CartaoDto cartaoDto) {
        try {
            var cartao = iCartaoBo.validarNovoCartao(hash, cartaoDto);
            return Response.ok(cartao).build();
        } catch (CriptoException e) {
            return Response.status(Response.Status.UNSUPPORTED_MEDIA_TYPE).build();
        } catch (LoginExpiradoException e) {
            return Response.status(Response.Status.PRECONDITION_FAILED).build();
        }
    }

    @Path("/cartao/{id}")
    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteCartao(@PathParam("id") Long id) {
        iCartaoBo.delete(id);
        return Response.ok().build();
    }


    @Path("/notification")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response orderChangedNotification(PagbankPayloadInput input) {

        if (systemProperties.isDebugMode()) {
            LogUtil.out(input.toString(), getClass());
        }

        var charge = input.getCharges().get(0);
        var paymentMethod = charge.getPayment_method().getType();
        var chargeStatus = charge.getStatus();

        if (paymentMethod.equals("PIX") && chargeStatus.equals("PAID")) {
            var confirmPaymentPixDTO = passageiroBo.findPushIdEndPassagemIdByEmail(input.getCustomer().getEmail());
            if (confirmPaymentPixDTO != null) {
                LogUtil.out("pushid: " + confirmPaymentPixDTO.getPushId() + " por email: " + input.getCustomer().getEmail(), getClass());

                var fcm = new FCM();
                fcm.addParam(FCM.TITLE, "Viagem autorizada");
                fcm.addParam(FCM.BODY, "Seu pagamento foi aprovado, sua viagem está autorizada");
                fcm.addParam(FCM.ACTION, "PIX_APROVADO");
                fcm.send(confirmPaymentPixDTO.getPushId());

                Passagem passagem;
                if (confirmPaymentPixDTO.getPassagemId() != null) {
                    passagem = passagemBo.load(confirmPaymentPixDTO.getPassagemId().longValue());
                } else {
                    passagem = new Passagem();
                }
                passagem.setComprovante(input.getId());
                passagem.setDataPagamento(charge.getPaid_at());
                passagem.setPago(true);
                passagem = passagemBo.persist(passagem);

                // region responsável por enviar ao motorista o passageiro que pagou por pix
                try {
                    var pv = iPassageiroViagemBo.byPassagem(passagem);
                    if (pv != null) {
                        var viagem = pv.getParadaEmbarque().getViagem();
                        var pvdto = new PassageiroViagemDto();
                        pvdto.setId(pv.getPassageiro().getId());
                        pvdto.setNome(pv.getPassageiro().getPessoa().getNome());
                        pvdto.setEmbarcou(false);
                        pvdto.setCpf(pv.getPassageiro().getPessoa().getCpf());
                        pvdto.setParadaEmbarque(ParadaDto.builder().id(pv.getParadaEmbarque().getId()).build());
                        pvdto.setParadaDesembarque(ParadaDto.builder().id(pv.getParadaDesembarque().getId()).build());
                        pvdto.setParaMim(true);

                        iViagemBo.enviarPassageirosParaMotorista(iViagemBo.motoristaDaViagem(viagem.getId()), pvdto);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                // endregion

                LogUtil.out("Pagamento PIX confirmado", getClass());

                return Response.ok().build();
            } else {
                return Response.status(Response.Status.PRECONDITION_FAILED).build();
            }
        } else {
            return Response.status(Response.Status.PAYMENT_REQUIRED).build();
        }
    }


}
