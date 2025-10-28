package mobi.audax.base.exception;

public class RotaEmUsoException extends Exception {

	public RotaEmUsoException() {
		super("Rota não pode ser alterada ou excluida pois está sendo usada em uma viagem!");
	}

}
