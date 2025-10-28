package mobi.audax.base.dto;

import java.util.Date;

import javax.ws.rs.Path;

import lombok.*;
import org.springframework.stereotype.Component;

import mobi.audax.base.bean.Motorista;
import mobi.audax.base.bean.Passageiro;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.bean.Viagem;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HistoricoDto {

    private Long id;
    private Double valor;
    private Date data;
    private String historico;
    private String nome_motorista;
    private PassageiroViagem passageiroViagem;
    private Viagem id_viagem;
    private int docCount;

}
