package mobi.audax.base.dto.passageiro.rota;

import lombok.Data;
import mobi.audax.base.dto.rota.CoordenadaDto;

@Data
public class PassageiroCoordenadaDto extends CoordenadaDto {

    private Long passageiro;

}
