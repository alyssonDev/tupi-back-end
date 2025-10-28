package mobi.audax.base.dto.viagem;

import lombok.Getter;
import lombok.Setter;
import mobi.audax.base.bean.PassageiroViagem;
import mobi.audax.base.dto.motorista.MotoristaViagem;
import mobi.audax.base.dto.parada.EmbarqueDesembarqueDto;
import mobi.audax.base.enumeration.TipoPagamentoEnum;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

@Getter
@Setter
public class ViagemPassageiroDto implements Serializable {

    private Long id;
    private String nome;
    private boolean embarcou;
    private Date dataEmbarque;
    private boolean desembarcou;
    private Date dataDesembarque;
    private boolean passagemCancelada;
    private TipoPagamentoEnum tipoPagamento;
    private MotoristaViagem motoristaViagem;
    private EmbarqueDesembarqueDto embarque;
    private EmbarqueDesembarqueDto desembarque;
    private boolean pago;
    private BigDecimal valor;


    @NotNull
    public static ViagemPassageiroDto convert(@NotNull PassageiroViagem data) {
        var entity = new ViagemPassageiroDto();

        var viagem = data.getParadaEmbarque().getViagem();
        entity.setId(viagem.getId());
        entity.setNome(viagem.getRota().getNome());
        entity.setEmbarcou(data.isEmbarcou());
        entity.setDataEmbarque(data.getDateEmbarque());
        entity.setDesembarcou(data.isDesembarcou());
        entity.setDataDesembarque(data.getDateDesembarque());
        entity.setPassagemCancelada(data.isCancelou());
        entity.setTipoPagamento(data.getPassagem().getTipoPagamento());
        entity.setPago(data.getPassagem().getPago());

        var mv = new MotoristaViagem();
        mv.setMarca(viagem.getMotorista().getVeiculo().getMarca());
        mv.setModelo(viagem.getMotorista().getVeiculo().getModelo());
        mv.setPlaca(viagem.getMotorista().getVeiculo().getPlaca());
        mv.setMotorista(viagem.getMotorista().getPessoa().getNome());
        mv.setFoto(viagem.getMotorista().getPessoa().getFotoPerfil().getCaminho());
        entity.setMotoristaViagem(mv);

        var embarque = new EmbarqueDesembarqueDto();
        embarque.setId(data.getParadaEmbarque().getParada().getId());
        embarque.setNome(data.getParadaEmbarque().getParada().getNome());
        embarque.setLatitude(data.getParadaEmbarque().getParada().getGeoPosicao().getX());
        embarque.setLongitude(data.getParadaEmbarque().getParada().getGeoPosicao().getY());
        entity.setEmbarque(embarque);


        var desembarque = new EmbarqueDesembarqueDto();
        desembarque.setId(data.getParadaDesembarque().getParada().getId());
        desembarque.setNome(data.getParadaDesembarque().getParada().getNome());
        desembarque.setLatitude(data.getParadaDesembarque().getParada().getGeoPosicao().getX());
        desembarque.setLongitude(data.getParadaDesembarque().getParada().getGeoPosicao().getY());
        entity.setDesembarque(desembarque);

        return entity;
    }


}