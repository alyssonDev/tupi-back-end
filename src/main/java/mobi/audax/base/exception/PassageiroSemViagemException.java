package mobi.audax.base.exception;

public class PassageiroSemViagemException extends Exception {
	public PassageiroSemViagemException() {
		super("O passageiro não confirmou nenhuma viagem ainda!");
	}
}
