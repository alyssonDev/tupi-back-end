package mobi.audax.base.dto;

import lombok.Data;

@Data
public class MotoristaUpdateDto {
	private Long id = 0L;
	private String email = "";
	private String senha;
	private String foto;
	private String celular = "";
	private String nome = "";
}
