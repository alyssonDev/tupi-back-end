package mobi.audax.base.dto.viagem;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import mobi.audax.base.enumeration.TipoPagamentoEnum;
import mobi.audax.base.restful.passageiro.dto.PassageiroNaoCadastradoDto;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PassageiroConfirmarViagemDto {

    private Long passageiro;
    private Long viagem;
    private Long paradaEmbarque;
    private Long paradaDesembarque;
    private String push;
    private boolean embarcou;
    private double valorPassagem;
    private Long idCartao;
    private TipoPagamentoEnum tipoPagamento;
    

    private boolean paraMim;

    private List<PassageiroNaoCadastradoDto> passageiroNaoCadastrados;

}
