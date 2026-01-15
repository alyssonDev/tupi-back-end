package mobi.audax.base.restful;

import mobi.audax.base.api.firebase.FCM;
import mobi.audax.base.bean.Passagem;
import mobi.audax.base.bo.IPassageiroBo;
import mobi.audax.base.bo.IPassageiroViagemBo;
import mobi.audax.base.bo.IPassagemBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.enumeration.PagbankPaymentModeEnum;
import mobi.audax.base.util.LogUtil;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.json.JsonObject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.text.SimpleDateFormat;

@Component
@Path("/webhook")
public class Webhook {

    @Autowired
    private SystemProperties systemProperties;
    @Autowired
    private IPassagemBo iPassagemBo;
    @Autowired
    private IPassageiroBo iPassageiroBo;
    @Autowired
    private IPassageiroViagemBo iPassageiroViagemBo;
    @Autowired
    private IViagemBo iViagemBo;

    @POST
    @Path("/pagbank")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response receberNotificacaoPagbank(String notification) {
        try {
            if (systemProperties.isDebugMode()) {
                LogUtil.out(notification, getClass());
            }

            var pagamento = new JSONObject(notification);

            String email = "";
            if (pagamento.has("customer") && !pagamento.isNull("customer")) {
                JSONObject customer = pagamento.getJSONObject("customer");
                if (customer.has("email")) {
                    email = customer.getString("email");
                }
            }

            var charge = pagamento.getJSONArray("charges").getJSONObject(0);
            var chargeId = charge.getString("id");
            var paidAt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS-03:00").parse(charge.getString("paid_at"));
            var status = charge.getString("status");
            var paymentMethod = charge.getJSONObject("payment_method").getString("type");

            if (systemProperties.isDebugMode()) {
                LogUtil.out("Email: " + email, getClass());
                LogUtil.out("paidAt: " + paidAt, getClass());
                LogUtil.out("status: " + status, getClass());
                LogUtil.out("paymentMethod: " + paymentMethod, getClass());
            }

            if (status.equalsIgnoreCase("PAID") && paymentMethod.equalsIgnoreCase("PIX")) {
                var confirmPaymentPixDTO = iPassageiroBo.findPushIdEndPassagemIdByEmail(email);
                if (confirmPaymentPixDTO != null) {
                    LogUtil.out("pushid: " + confirmPaymentPixDTO.getPushId() + " por email: " + email, getClass());

                    var fcm = new FCM();
                    fcm.addParam(FCM.TITLE, "Viagem autorizada");
                    fcm.addParam(FCM.BODY, "Seu pagamento foi aprovado, sua viagem está autorizada");
                    fcm.addParam(FCM.ACTION, "PIX_APROVADO");
                    fcm.send(confirmPaymentPixDTO.getPushId());

                    Passagem passagem;
                    if (confirmPaymentPixDTO.getPassagemId() != null) {
                        passagem = iPassagemBo.load(confirmPaymentPixDTO.getPassagemId().longValue());
                    } else {
                        passagem = new Passagem();
                    }
                    passagem.setComprovante(chargeId);
                    passagem.setDataPagamento(paidAt);
                    passagem.setPago(true);
                    passagem = iPassagemBo.persist(passagem);

                    // region responsável por enviar ao motorista o passageiro que pagou por pix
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
                    // endregion

                    LogUtil.out("Pagamento PIX confirmado", getClass());

                    return Response.ok().build();
                }
            }
            return Response.status(Response.Status.PRECONDITION_FAILED).build();

        } catch (Exception e) {
            LogUtil.out(e, getClass());
            return Response.status(Response.Status.PAYMENT_REQUIRED).build();
        }
    }

}
