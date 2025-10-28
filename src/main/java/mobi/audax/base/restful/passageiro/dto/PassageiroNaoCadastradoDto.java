package mobi.audax.base.restful.passageiro.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PassageiroNaoCadastradoDto {

    private String nome;
    private String documento;

}
