package mobi.audax.base.exception;

public class PassageiroEmViagemException extends Exception {
	public PassageiroEmViagemException() {
		super("No momento o passageiro está em uma viagem!");
	}
}
