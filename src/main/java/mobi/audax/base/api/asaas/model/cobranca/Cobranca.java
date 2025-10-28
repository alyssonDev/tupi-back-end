package mobi.audax.base.api.asaas.model.cobranca;

import lombok.Data;

@Data
public class Cobranca {

    private String customer;
    private String billingType = "CREDIT_CARD";
    private String dueDate;
    private double value;
    private String description;
    private String externalReference;
    private CreditCard creditCard;
    private CreditCardHolderInfo creditCardHolderInfo;
    private String creditCardToken;
}
