package mobi.audax.base.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PagbankPaymentStatusEnum {

    UNKNOW("Desconhecido", false),
    AGUARDANDO_PAGAMENTO("Aguardando pagamento", false),
    EM_ANALISE("Em análise", false),
    PAGA("Paga", true),
    DISPONIVEL("Disponível", true),
    EM_DISPUTA("Em disputa", false),
    DEVOLVIDA("Devolvida", false),
    CANCELADA("Cancelada", false),
    DEBITADO("Debitado", false),
    RETENCAO_TEMPORARIA("Retenção temporária", false);
    private final String description;
    private final boolean pago;

    public static PagbankPaymentStatusEnum valueOf(int ordinal) {
        if (ordinal >= 0 && ordinal < values().length) {
            return values()[ordinal];
        } else {
            return UNKNOW;
        }
    }

}
