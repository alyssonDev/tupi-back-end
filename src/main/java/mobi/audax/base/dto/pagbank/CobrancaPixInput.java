package mobi.audax.base.dto.pagbank;

import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CobrancaPixInput {

	private String cpf;
	private double valor;
	private String nome;
	private String email;
	
}
