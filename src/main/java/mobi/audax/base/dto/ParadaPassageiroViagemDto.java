package mobi.audax.base.dto;

import java.util.List;
import lombok.Data;

import mobi.audax.base.dto.viagem.PassageiroConfirmarViagemDto;

@Data
public class ParadaPassageiroViagemDto {

    private Long viagem;
    private Long parada;
    private List<PassageiroConfirmarViagemDto> paradaPassageiroViagem;

}
