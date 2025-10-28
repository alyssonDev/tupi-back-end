package mobi.audax.base.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class Charges {
	private String id;
    private String reference_id;
    private String status;
    private Timestamp created_at;
    private Timestamp paid_at;
    private String description;
    private Amount amount;
    private PaymentResponse payment_response;
    private PaymentMethod payment_method;
    private Link[] links;
}
