package mobi.audax.base.restful.motorista.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import mobi.audax.base.restful.dto.OcorrenciaDto;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OcorrenciaMotoristaDto extends OcorrenciaDto {

    private Long motorista;

}
