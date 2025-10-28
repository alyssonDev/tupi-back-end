package mobi.audax.base.dto;

import lombok.Data;
import mobi.audax.base.api.asaas.model.cobranca.TipoCobrancaEnum;

@Data
public class CartaoDto {
	/**
	 * {"anoExpiracao":"26","cvv":"123","holder":"JOSE DA SILVA","mesExpiracao":"12","numero":"4111111111111111","tipoCartao":0}
	 */
	
	private String numero; 
	private String creditCardBrand;
	private String creditCardToken;
	private Boolean defaultPayment;
	private TipoCobrancaEnum tipoCartao;
	private String mesExpiracao;
	private String anoExpiracao;
	private String holder;
	private String cvv;
	
	
}
