package mobi.audax.base.dto;

import lombok.Data;

import mobi.audax.base.dto.rota.CoordenadaDto;

@Data
public class FinalizarViagemDto {
    public Long getViagem() {
        return this.viagem;
    }
    public boolean isConcluidoAntesDestino() {
        return this.concluidoAntesDestino;
    }
    public CoordenadaDto getPosicao() {
        return this.posicao;
    }

    private Long motorista;
    private Long viagem;
    private CoordenadaDto posicao;
    private boolean concluidoAntesDestino;

}
