package mobi.audax.base.dto.parada;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.*;
import mobi.audax.base.dto.rota.CoordenadaDto;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParadaDto extends CoordenadaDto {

    private Long id;
    private String nome;
    
    @Deprecated
    private Long id_parada;

}
