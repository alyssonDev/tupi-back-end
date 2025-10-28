package mobi.audax.base.api.asaas.model.costumer;

import lombok.Data;

@Data
public class Costumers {

    private String name;
    private String email;
    private String phone;
    private String mobilePhone;
    private String cpfCnpj;
    private String postalCode;
    private String address;
    private String addressNumber;
    private String complement;
    private String province;
    private String externalReference;
    private boolean notificationDisabled;
    private String additionalEmails;
    private String municipalInscription;
    private String stateInscription;
    private String observations;

}
