package mobi.audax.base.commons;

import java.io.Serializable;
import java.util.List;

import mobi.audax.base.util.Consulta;

public interface IOperations<T extends Serializable> {

    T load(Long id);

    List<T> listall();

    List<T> listall(String[] order);

    List<T> list(Consulta consulta);

    T persist(final T entity);

    List<T> persist(final List<T> entities);

    /**
     *  Função tenta excluir o registro, caso ocorra DataIntegrityViolationException o sistema irá realizar um <i>softdelete</i> do registro e removerá a parada das rotas.
     *
     * @param entityId Long
     */
    void delete(final long entityId);
}
