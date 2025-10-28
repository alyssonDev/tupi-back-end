package mobi.audax.base.dto;

import lombok.Data;

@Data
public class CobrancaPixDto {
	private String idCobranca;
	private String customer;
	private double value;
	private String status;
	private String externalReference;
	private String invoiceUrl;
}
 