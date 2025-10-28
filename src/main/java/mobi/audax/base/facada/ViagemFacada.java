package mobi.audax.base.facada;

import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import mobi.audax.base.bo.IPrecoBaseBo;
import mobi.audax.base.bo.IViagemBo;
import mobi.audax.base.dto.viagem.TempoParadaDto;

@Service
public class ViagemFacada {

    @Autowired
    private IViagemBo viagemBo;
    @Autowired
    private IPrecoBaseBo precoBaseBo;

    public List<TempoParadaDto> getValoresPassagens(@NotNull List<TempoParadaDto> rotas) {
        var precoBase = precoBaseBo.getLast();
        rotas.forEach(rota -> {
            rota.setValorPassagem(viagemBo.calcularPassagem(rota.getDistanciaParadaDestino(), rota.getTempoParadaDestino(), precoBase));
        });
        return rotas;
    }

}
