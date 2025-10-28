package mobi.audax.base.exception;

public class CancelamentoNaoAutorizadoException extends Exception {

    public CancelamentoNaoAutorizadoException() {
        super("Cancelamento do pagamento não pode ser realizado.");
    }

}
