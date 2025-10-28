package mobi.audax.base.restful.passageiro.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import mobi.audax.base.restful.dto.OcorrenciaDto;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OcorrenciaPassageiroDto extends OcorrenciaDto {

    private Long passageiro;

}
