package mobi.audax.base.exception;

public class SenhaException extends Exception {

    public SenhaException() {
        super("Essa senha está incorreta. Verifique se você está usando GenerateSwagger senha da sua conta.");
    }

}
