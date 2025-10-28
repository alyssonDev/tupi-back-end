package mobi.audax.base.exception.motorista;

public class MotorisatNotFoundException extends Exception {
	public MotorisatNotFoundException() {
		super("Motorista não possui registro no sistema!");
	}
}
