package mobi.audax.base.dto.pagbank;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.config.SystemProperties;
import mobi.audax.base.dto.PassageiroViagemDto;
import mobi.audax.base.util.LogUtil;
import mobi.audax.base.util.Util;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.UUID;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CobrancaPixPagbank {

    @JsonProperty("reference_id")
    private String reference;
    private String description;
    private CustomerDto customer;
    @JsonProperty("qr_codes")
    private QrCodeDto[] qrcodes;
    @JsonProperty("notification_urls")
    private String[] notificationUrls;

    @NotNull
    public static CobrancaPixPagbank convertInputOutput(CobrancaPixInput input, SystemProperties systemProperties) {
        var valor = (int) (input.getValor() * 100.0); // converter para centavos
        return CobrancaPixPagbank.builder()
                .reference(UUID.randomUUID().toString())
                .description("VIAGEM TUPI")
                .customer(CustomerDto.builder()
                        .name(input.getNome())
                        .email(input.getEmail())
                        .cpf(Util.zeroFill(input.getCpf(), 11))
                        .build())
                .qrcodes(new QrCodeDto[] {
                        new QrCodeDto(new AmountDto(valor, "BRL"))
                })
                .notificationUrls(new String[]{ systemProperties.getPaymentNotificationUrl() })
                .build();
    }

}
