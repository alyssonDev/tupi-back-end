package mobi.audax.base.dto.passageiro;

import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.bean.Cartao;
import mobi.audax.base.bean.Pessoa;
import mobi.audax.base.bean.Veiculo;

@Getter
@Setter
public class PassageiroDto {

    private Long id;
    private String email;
    private String cidade;
    private String senha;
    private String fileFotoPerfil;
    private Pessoa pessoa;
	private String fireBaseId;
	private String pushId;

}
