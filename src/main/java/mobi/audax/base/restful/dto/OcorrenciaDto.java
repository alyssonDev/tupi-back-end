package mobi.audax.base.restful.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import mobi.audax.base.enumeration.OcorrenciaEnum;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OcorrenciaDto {

    private OcorrenciaEnum ocorrenciaEnum;
    private String acontecimento;
    private Long viagem;

}
