package mobi.audax.base.dto;

import lombok.*;
import mobi.audax.base.dto.parada.ParadaDto;
import org.apache.struts2.json.annotations.JSON;

import javax.xml.bind.annotation.XmlTransient;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PassageiroViagemDto {

    private Long id;
    private String nome;
    private Long cpf;
    private boolean embarcou;
    private boolean desembarcou;
    private String push;
    private boolean paraMim;
    private ParadaDto paradaEmbarque;
    private ParadaDto paradaDesembarque;
    private Long idCartao;

    @XmlTransient
    @JSON(serialize = false)
    public String getPush() {
        return push;
    }
}
