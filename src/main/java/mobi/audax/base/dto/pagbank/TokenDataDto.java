package mobi.audax.base.dto.pagbank;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TokenDataDto implements Serializable {


    @JsonProperty("requestor_id")
    private String requestorId;
    private String wallet;
    private String cryptogram;
    @JsonProperty("ecommerce_domain")
    private String ecommerceDomain;
    @JsonProperty("assurance_level")
    private int assuranceLevel;

}
