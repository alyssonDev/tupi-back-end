package mobi.audax.base.dto.motorista;

import lombok.*;

import java.io.Serializable;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MotoristaViagem implements Serializable {

    private String motorista;
    private String placa;
    private String modelo;
    private String marca;
    private String foto;

}
