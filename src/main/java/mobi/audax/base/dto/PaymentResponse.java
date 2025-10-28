package mobi.audax.base.dto;

import lombok.Data;

@Data
public class PaymentResponse {
	private String code;
    private String message;
    private String reference;
}
