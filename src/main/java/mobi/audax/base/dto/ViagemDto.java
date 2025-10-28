package mobi.audax.base.dto;


import lombok.Data;

import mobi.audax.base.dto.rota.CoordenadaDto;

@Data
public class ViagemDto {
    public Long getId() { return this.id; }
    public Long getRota() { return this.rota; }
    public Long getMotorista() { return this.motorista; }
    public CoordenadaDto getPosicao() { return this.posicao; }
    public String getPush() { return this.push; }

    private Long id;
    private Long rota;
    private Long motorista;
    private CoordenadaDto posicao;
    private String push;

}
