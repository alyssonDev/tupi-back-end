package mobi.audax.base.dto;

import lombok.*;

import java.math.BigInteger;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProximoParadaDto {

    private BigInteger passageiroViagem;
    private String push;
    private String marca;
    private String modelo;
    private String placa;
    private String motorista;
    private double distancia;

}
