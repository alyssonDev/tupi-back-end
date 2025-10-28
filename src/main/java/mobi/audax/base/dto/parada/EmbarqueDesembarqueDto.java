package mobi.audax.base.dto.parada;

import lombok.Data;

@Data
public class EmbarqueDesembarqueDto {

	private Long id;
	private String nome;
	private double latitude;
	private double longitude;
}
