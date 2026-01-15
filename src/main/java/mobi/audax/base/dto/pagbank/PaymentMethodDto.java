package mobi.audax.base.dto.pagbank;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentMethodDto implements Serializable {

    private TypePayment type;
    private Integer installments;
    private CardDto card;
    private boolean capture;

}
