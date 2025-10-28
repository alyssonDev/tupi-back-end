package mobi.audax.base.api.asaas.model.cobranca;

import lombok.Data;

@Data
public class CreditCardHolderInfo {

    private String name;
    private String email;
    private String cpfCnpj;
    private String postalCode;
    private String addressNumber;
    private String addressComplement;
    private String phone;
    private String mobilePhone;

}
