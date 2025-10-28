package mobi.audax.base.exception;

import java.io.IOException;

public class EntityNotFoundException extends IOException {

    public EntityNotFoundException(String entity) {
        super("Nenhuma entidade foi enviada na função. Entidade: " + entity);
    }

}
