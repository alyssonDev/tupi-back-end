package mobi.audax.base.exception;

public class PassageiroNoTransporteException extends Exception {
	public PassageiroNoTransporteException() {
		super("Não é possivel finalizar a viagem pois ainda existem passageiros no transporte!");
	}
}
