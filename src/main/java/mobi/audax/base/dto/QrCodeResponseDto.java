package mobi.audax.base.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.google.gson.annotations.SerializedName;
import lombok.*;

import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ToString
public class QrCodeResponseDto implements Serializable {

    private Amount amount;
    private Link[] links;
    @SerializedName("expiration_date")
    @JsonProperty("expiration_date")
    private Date expirationDate;
    private String text;
    @JsonProperty("created_at")
    private final Date createdAt = new Date();

}
