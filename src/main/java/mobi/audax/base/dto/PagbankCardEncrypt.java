package mobi.audax.base.dto;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class PagbankCardEncrypt implements Serializable {

    private String publicKey;
    private String holder;
    private String number;
    private String expMonth;
    private String expYear;
    private String securityCode;
    private String uuid;

}
