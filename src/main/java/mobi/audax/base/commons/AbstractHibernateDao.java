package mobi.audax.base.commons;

import com.google.common.base.Preconditions;

import mobi.audax.base.util.Consulta;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.criteria.CriteriaDelete;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.CriteriaSpecification;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.springframework.beans.factory.annotation.Autowired;

@SuppressWarnings("unchecked")
public abstract class AbstractHibernateDao<T extends Serializable> implements IOperations<T> {

    private final Class<T> clazz;
    private List<Predicate> predicates = new ArrayList<>();

    @Autowired
    protected SessionFactory sessionFactory;

    public AbstractHibernateDao(Class<T> clazz) {
        this.clazz = Preconditions.checkNotNull(clazz);
    }

    @Override
    public T load(Long id) {
        return (T) getCurrentSession().get(clazz, id);
    }

    @Override
    public List<T> list(final Consulta consulta) {
        var criteria = getCurrentSession().createCriteria(clazz);
        var alias = consulta.getAliasTable();
        if (!alias.isEmpty()) {
            alias.forEach((ha) -> {
                criteria.createAlias(ha.getTableJoin(), ha.getAlias(), ha.getJoinType());
            });
        }
        consulta.getCondicaoConsulta().stream().forEach((criterion) -> {
            criteria.add(criterion);
        });

        criteria.setProjection(Projections.rowCount());
        consulta.setQtdResultados(((Long) criteria.uniqueResult()).intValue());
        criteria.setProjection(null);

        criteria.setFirstResult(consulta.getPaginacao()).setMaxResults(consulta.getLimiteResultados());
        if (consulta.getOrders() != null && !consulta.getOrders().isEmpty()) {
            consulta.getOrders().stream().forEach((order) -> {
                criteria.addOrder(order);
            });
        } else {
            criteria.addOrder(Order.asc(consulta.getCampo()));
        }

        criteria.setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);
        return criteria.list();
    }

    @Override
    public List<T> listall() {
        var sql = "FROM " + clazz.getName();
        return getCurrentSession().createQuery(sql).list();
    }

    @Override
    public List<T> listall(String[] order) {
        var cb = getCurrentSession().getCriteriaBuilder();
        var cq = cb.createQuery(clazz);
        var root = cq.from(clazz);
        for (var s : order) {
            if (StringUtils.endsWithIgnoreCase(s, " DESC")) {
                s = StringUtils.replaceIgnoreCase(s, " DESC", "");
                cq.orderBy(cb.desc(root.get(s)));
            } else {
                s = StringUtils.replaceIgnoreCase(s, " ASC", "");
                cq.orderBy(cb.asc(root.get(s)));
            }
        }
        return getResultList(cq);
    }

    @Override
    public T persist(T entity) {
        Preconditions.checkNotNull(entity);
        return (T) getCurrentSession().merge(entity);
    }

    @Override
    public List<T> persist(List<T> entities) {
        List<T> list = new ArrayList<>();
        for (var t : entities) {
            Preconditions.checkNotNull(t);
            t = (T) getCurrentSession().merge(t);
            list.add(t);
        }
        return list;
    }

    @Override
    public void delete(final long entityId) {
        final var entity = load(entityId);
        Preconditions.checkState(entity != null);
        Preconditions.checkNotNull(entity);
        getCurrentSession().delete(entity);
    }

    protected final Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    public T getSingleResultOrNull(CriteriaQuery cq, OnBeforeResponse beforeResponse) {
        EntityManager entityManager = null;
        try {
            var factory = getCurrentSession().getEntityManagerFactory();
            entityManager = factory.createEntityManager();

            List<T> list = entityManager.createQuery(cq)
                    .setMaxResults(1)
                    .getResultList();

            T val = null;
            if (!list.isEmpty()) {
                val = list.get(0);
            }
            if (beforeResponse != null) {
                beforeResponse.onCall(val);
            }
            return val;
        } finally {
            if (entityManager != null && entityManager.isOpen()) {
                entityManager.close();
            }
        }
    }

    public T getSingleResultOrNull(CriteriaQuery cq) {
        return getSingleResultOrNull(cq, null);
    }

    public List<T> getResultList(CriteriaQuery cq, OnBeforeResponse beforeResponse) {
        EntityManager entityManager = null;
        try {
            var factory = getCurrentSession().getEntityManagerFactory();
            entityManager = factory.createEntityManager();
            var list = entityManager.createQuery(cq).getResultList();
            if (beforeResponse != null) {
                beforeResponse.onCall(list);
            }
            return list;
        } finally {
            if (entityManager != null && entityManager.isOpen()) {
                entityManager.close();
            }
        }
    }

    public List<T> getResultList(CriteriaQuery cq) {
        return getResultList(cq, null);
    }

    public List<T> getResultList(CriteriaQuery cq, int offset, int limit) {
        EntityManager entityManager = null;
        try {
            var factory = getCurrentSession().getEntityManagerFactory();
            entityManager = factory.createEntityManager();
            return entityManager.createQuery(cq)
                    .setFirstResult(offset)
                    .setMaxResults(limit)
                    .getResultList();
        } finally {
            if (entityManager != null && entityManager.isOpen()) {
                entityManager.close();
            }
        }
    }

    public int executeUpdate(CriteriaQuery cq) {
        EntityManager entityManager = null;
        try {
            var factory = getCurrentSession().getEntityManagerFactory();
            entityManager = factory.createEntityManager();
            return entityManager.createQuery(cq).executeUpdate();
        } finally {
            if (entityManager != null && entityManager.isOpen()) {
                entityManager.close();
            }
        }
    }

    public int executeUpdate(CriteriaDelete cq) {
        EntityManager entityManager = null;
        try {
            var factory = getCurrentSession().getEntityManagerFactory();
            entityManager = factory.createEntityManager();
            return entityManager.createQuery(cq).executeUpdate();
        } finally {
            if (entityManager != null && entityManager.isOpen()) {
                entityManager.close();
            }
        }
    }

    protected void startPredicate() {
        this.predicates = new ArrayList<>();
        this.predicates.clear();
    }

    /**
     * Adiciona um novo Predicate para uma lista. Iniciar o processo por `startPredicate`
     *
     * @param predicate
     */
    protected void addPredicate(Predicate predicate) {
        this.predicates.add(predicate);
    }

    protected Predicate[] getPredicates() {
        return this.predicates.toArray(Predicate[]::new);
    }

    public interface OnBeforeResponse {

        void onCall(Object object);
    }
}
