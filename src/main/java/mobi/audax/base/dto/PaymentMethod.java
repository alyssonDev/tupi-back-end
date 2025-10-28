package mobi.audax.base.dto;

import lombok.Data;

@Data
public class PaymentMethod {
	private String type;
    private Pix pix;
}
