package mobi.audax.base.dto.pagbank;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChargeDto implements Serializable {

    private String id;
    private String reference_id;
    private String description;
    private BillingStatus status;
    private String created_at;
    private String paid_at;
    private PaymentMethodDto payment_method;
    private PaymentResponseDto payment_response;
    private AmountDto amount;
    private List<LinkDto> links;
    private List<String> notification_urls;

}