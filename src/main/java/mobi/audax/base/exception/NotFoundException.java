package mobi.audax.base.exception;

public class NotFoundException extends Exception {
	public NotFoundException(Class clazz) {
		super(clazz.getSimpleName() + " não possui registro no sistema!");
	}
}
