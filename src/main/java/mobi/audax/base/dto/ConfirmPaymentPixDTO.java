package mobi.audax.base.dto;

import java.math.BigInteger;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmPaymentPixDTO {

	private BigInteger passagemId;
	private String pushId;
	
}
