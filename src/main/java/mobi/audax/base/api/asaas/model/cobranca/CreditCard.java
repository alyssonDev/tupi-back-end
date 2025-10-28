package mobi.audax.base.api.asaas.model.cobranca;

import lombok.Data;

@Data
public class CreditCard {

    private String holderName;
    private String number;
    private String expiryMonth;
    private String expiryYear;
    private String ccv;

}
