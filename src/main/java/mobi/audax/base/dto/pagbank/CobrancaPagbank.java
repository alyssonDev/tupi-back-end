package mobi.audax.base.dto.pagbank;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.util.LogUtil;
import mobi.audax.base.util.Util;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.UUID;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CobrancaPagbank {

    @JsonProperty("reference_id")
    private String reference;
    private String description;
    private AmountDto amount;
    @JsonProperty("payment_method")
    private PaymentMethodDto paymentMethod;
    @JsonProperty("notification_urls")
    private String[] notificationUrls;

    public static CobrancaPagbank convertPassageiroViagem(String encryptedCard, PassageiroViagemDto passageiroViagemDto, PassageiroViagem passageiroViagem, SystemProperties systemProperties) {
        LogUtil.out("Valor da viagem:" + passageiroViagem.getValorPassagem(), CobrancaPagbank.class);

        var valor = (int) (passageiroViagem.getValorPassagem() * 100.0); // converter para centavos

        return CobrancaPagbank.builder()
                .reference(UUID.randomUUID().toString())
                .description("VIAGEM TUPI")
                .amount(new AmountDto(valor, "BRL"))
                .paymentMethod(PaymentMethodDto.builder()
                        .type(TypePayment.CREDIT_CARD)
                        .installments(1)      
                        .card(new CardDto(encryptedCard))
                        .build())
                .notificationUrls(new String[]{
                        systemProperties.getPaymentNotificationUrl()
                })
                .build();
    }
}
