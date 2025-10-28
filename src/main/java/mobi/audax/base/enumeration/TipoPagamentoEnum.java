package mobi.audax.base.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TipoPagamentoEnum {

    CREDITO("Cartão de crédito"),
    DEBITO("Cartão de débito"),
    PIX("PIX");
    private final String description;

}
