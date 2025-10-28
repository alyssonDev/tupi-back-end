package mobi.audax.base.exception;

public class CriptoException extends Exception {

    /**
     * Constructs a new exception with {@code null} as its detail message.
     * The cause is not initialized, and may subsequently be initialized by a
     * call to {@link #initCause}.
     */
    public CriptoException() {
        super("Não foi possível codificar/decodificar a criptografia do objeto. Favor informe a chave correta e tente novamente.");
    }
}
