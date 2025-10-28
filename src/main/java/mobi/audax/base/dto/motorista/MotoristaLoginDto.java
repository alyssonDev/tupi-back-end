package mobi.audax.base.dto.motorista;

import java.util.List;
import lombok.Data;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.dto.RotaDto;

@Data
public class MotoristaLoginDto {

    private Motorista motorista;
    private List<RotaDto> rotas;

}
