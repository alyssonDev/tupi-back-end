package mobi.audax.base.dto.viagem;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import mobi.audax.base.dto.motorista.MotoristaViagem;
import mobi.audax.base.dto.parada.ParadaDto;
import mobi.audax.base.dto.rota.CoordenadaDto;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TempoParadaDto {
    public double getDistanciaParadaDestino() {
        return this.distanciaParadaDestino;
    }
    public int getTempoParadaDestino() {
        return this.tempoParadaDestino != null ? this.tempoParadaDestino : 0;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private ParadaDto destino;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonProperty("posicaoMotorista")
    private CoordenadaDto coordenadaDto;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private ParadaDto embarque;
    private Long viagem;
    private Integer tempoMotoristaParada;
    private Integer tempoParadaDestino;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private double distanciaParadaDestino;
    private double valorPassagem;

    private MotoristaViagem motoristaViagem;

}
