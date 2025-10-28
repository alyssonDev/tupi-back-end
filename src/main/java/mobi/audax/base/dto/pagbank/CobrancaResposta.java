package mobi.audax.base.dto.pagbank;

import java.sql.Timestamp;
import java.util.List;

import lombok.Data;

@Data
public class CobrancaResposta {

	private Timestamp paid_at;
	private AmountDto amount;
	private List<String> notification_urls;
	private Timestamp created_at;
	private PaymentResponseDto payment_response;
	private String id;
	private String referenceId;
	private PaymentMethodDto payment_method;
	private String status;
}
