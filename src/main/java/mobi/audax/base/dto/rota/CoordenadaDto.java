package mobi.audax.base.dto.rota;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CoordenadaDto {

    private Double latitude;
    private Double longitude;
    private String nome;
    private Long id;

}
