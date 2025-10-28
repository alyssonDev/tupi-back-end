package mobi.audax.base.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PagbankPaymentModeEnum {

    CARTAO_CREDITO(1, "Cartão de crédito"),
    DEBITO(3, "Débito online"),
    BOLETO(2, "Boleto"),
    PIX(11, "PIX"),
    UNKNOW(-1, "Desconhecido");

    private PagbankPaymentModeEnum() {
        this.code = -1;
        this.description = "";
    }
    private final int code;
    private final String description;

    /**
     * Função para buscar o enum referente ao seu code
     * @param code Int
     * @return {@link PagbankPaymentModeEnum}
     */
    public static PagbankPaymentModeEnum fromCode(int code) {
        for (var value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return UNKNOW;
    }

}
