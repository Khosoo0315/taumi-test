/*
 * Тус програм нь Мобиком корпорацийн өмч болно. Тус програмыг
 * ашиглах, өөрчлөх, хуулбарлах, зарах нь хориотой.
 */
package mn.mobicom.cib.entities.facade;

import java.util.ArrayList;
import java.util.List;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.Query;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import mn.mobicom.cib.helper.ExceptionWrapper;

/**
 *
 * @author Энхбазар
 * @param <T>
 */
public abstract class AbstractFacade<T> {

    private final Class<T> entityClass;

    public AbstractFacade(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected abstract EntityManager getEntityManager();

    public T create(T entity) {
        getEntityManager().persist(entity);
        getEntityManager().flush();
        return entity;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public T createSafe(T entity) throws ExceptionWrapper {
        try {
            getEntityManager().persist(entity);
            getEntityManager().flush();
            return entity;
        } catch (Throwable ex) {
            throw new ExceptionWrapper(ex);
        }
    }

    public T edit(T entity) {
        getEntityManager().merge(entity);
        getEntityManager().flush();
        return entity;
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public T editSafe(T entity) throws ExceptionWrapper {
        try {
            getEntityManager().merge(entity);
            getEntityManager().flush();
            return entity;
        } catch (Throwable ex) {
            throw new ExceptionWrapper(ex);
        }
    }

    public void remove(T entity) {
        getEntityManager().remove(getEntityManager().merge(entity));
    }

    public T find(Object id) {
        return getEntityManager().find(entityClass, id);
    }

    public T find(Object id, LockModeType lockMode) {
        return getEntityManager().find(entityClass, id, lockMode);
    }

    public void refresh(T entity, LockModeType lockMode) {
        getEntityManager().refresh(entity, lockMode);
    }

    public List<T> findAll() {
        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        cq.select(cq.from(entityClass));
        return getEntityManager().createQuery(cq).getResultList();
    }

    public List<T> findRange(int[] range) {
        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        cq.select(cq.from(entityClass));
        Query q = getEntityManager().createQuery(cq);
        q.setMaxResults(range[1] - range[0] + 1);
        q.setFirstResult(range[0]);
        return q.getResultList();
    }

    public List<T> findWithIds(List<Integer> ids, String field) {

        if (ids == null) {
            return null;
        }

        if (ids.isEmpty()) {
            return new ArrayList<>();
        }

        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        Root root = cq.from(entityClass);
        cq.select(root);
        Expression<Integer> idExpr = root.get(field);
        Predicate idPredicate = idExpr.in(ids);
        cq.where(idPredicate);

        Query q = getEntityManager().createQuery(cq);
        return q.getResultList();
    }

    public <D> List<T> findWithValues(List<D> values, String field) {
        return findWithValues(values, field, false);
    }

    public <D> List<T> findWithValues(List<D> values, String field, Boolean distinct) {

        if (values == null) {
            return null;
        }

        if (values.isEmpty()) {
            return new ArrayList<>();
        }

        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        Root root = cq.from(entityClass);
        cq.select(root);
        if (distinct) {
            cq.distinct(distinct);
        }
        Expression<D> expr = root.get(field);
        Predicate idPredicate = expr.in(values);
        cq.where(idPredicate);

        Query q = getEntityManager().createQuery(cq);
        return q.getResultList();
    }

    public List<T> findWithIds(List<Integer> ids, String field, String sort) {
        return findWithIds(ids, field, sort, false);
    }

    public List<T> findWithIds(List<Integer> ids, String field, String sort, Boolean distinct) {

        if (ids == null) {
            return null;
        }

        if (ids.isEmpty()) {
            return new ArrayList<>();
        }

        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        Root root = cq.from(entityClass);
        cq.select(root);
        if (distinct) {
            cq.distinct(distinct);
        }
        Expression<Integer> idExpr = root.get(field);
        Predicate idPredicate = idExpr.in(ids);
        cq.where(idPredicate);
        cq.orderBy(sort(root, sort));
        Query q = getEntityManager().createQuery(cq);
        return q.getResultList();
    }

    public List<Order> sort(Root<T> root, String sort) {
        List<Order> orders = new ArrayList<>();
        if (sort != null) {
            CriteriaBuilder cb = getEntityManager().getCriteriaBuilder();
            String[] sorts = sort.split("[ ;,]+");
            for (String s : sorts) {
                String field = s;
                boolean asc = true;
                if (s.startsWith("-")) {
                    asc = false;
                    field = s.substring(1);
                }
                try {
                    Path<T> p = root.get(field);
                    orders.add(asc ? cb.asc(p) : cb.desc(p));
                } catch (Exception ex) {
                }
            }
        }
        return orders;
    }

    public int count() {
        CriteriaQuery cq = getEntityManager().getCriteriaBuilder().createQuery();
        Root<T> rt = cq.from(entityClass);
        cq.select(getEntityManager().getCriteriaBuilder().count(rt));
        Query q = getEntityManager().createQuery(cq);
        return ((Long) q.getSingleResult()).intValue();
    }

    public void lock(T entity, LockModeType lockMode) {
        getEntityManager().lock(entity, lockMode);
    }
}
