/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.entities.facade;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import mn.mobicom.cib.entities.CheckUserDataLog;
import mn.mobicom.cib.entities.query.CheckUserDataLogQuery;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class CheckUserDataLogFacade extends AbstractFacade<CheckUserDataLog> {

    @PersistenceContext(unitName = "CIB.PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public CheckUserDataLogFacade() {
        super(CheckUserDataLog.class);
    }

    private Predicate filter(Root<CheckUserDataLog> root, CheckUserDataLogQuery q) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        Predicate p = cb.and();
        if (q.getChannel() != null) {
            p = cb.and(p, cb.equal(root.get("channel"), q.getChannel()));
        }
        if (q.getSubChannel() != null) {
            p = cb.and(p, cb.equal(root.get("subChannel"), q.getSubChannel()));
        }
        if (q.getRegNo() != null) {
            p = cb.and(p, cb.equal(root.get("regNo"), q.getRegNo()));
        }
        return p;
    }

    public List<CheckUserDataLog> getCheckDataLogList(CheckUserDataLogQuery q) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<CheckUserDataLog> cq = cb.createQuery(CheckUserDataLog.class);
        Root<CheckUserDataLog> root = cq.from(CheckUserDataLog.class);
        cq.select(root);
        cq.where(filter(root, q));
        cq.orderBy(sort(root, q.getSort()));
        TypedQuery<CheckUserDataLog> query = em.createQuery(cq);
        if (q.getOffset() != null) {
            query.setFirstResult(q.getOffset());
        }
        if (q.getLimit() != null) {
            query.setMaxResults(q.getLimit());
        }
        return query.getResultList();
    }

    public CheckUserDataLog getCheckDataLog(CheckUserDataLogQuery q) {
        CheckUserDataLog rs = new CheckUserDataLog();
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<CheckUserDataLog> cq = cb.createQuery(CheckUserDataLog.class);
        Root<CheckUserDataLog> root = cq.from(CheckUserDataLog.class);
        cq.select(root);
        cq.where(filter(root, q));
        TypedQuery<CheckUserDataLog> query = em.createQuery(cq);
        query.setFirstResult(0);
        query.setMaxResults(1);
        List<CheckUserDataLog> result = query.getResultList();
        if (!result.isEmpty()) {
            rs = result.get(0);
        }
        return rs;
    }

    public List<Object[]> getCheckDataLogLast(CheckUserDataLogQuery q) {
        Query query = em.createNativeQuery("select * from check_user_data_log\n"
                + "where reg_no = :regNo\n"
                + "and channel = :channel\n"
                + "and sub_channel = :subChannel\n"
                + "and create_date > :date\n"
                + "ORDER BY id \n"
                + "DESC LIMIT 1");
        query.setParameter("regNo", q.getRegNo());
        query.setParameter("channel", q.getChannel());
        query.setParameter("subChannel", q.getSubChannel());
        query.setParameter("date", q.getDate());
        return query.getResultList();
    }

    public Object getCheckDataLogLastdata(CheckUserDataLogQuery q) {
        Query query = em.createNativeQuery("select gw_response from check_user_data_log\n"
                + "where reg_no = :regNo\n"
                + "and channel = :channel\n"
                + "and sub_channel = :subChannel\n"
                + "and create_date > :date\n"
                + "ORDER BY id \n"
                + "DESC LIMIT 1");
        query.setParameter("regNo", q.getRegNo());
        query.setParameter("channel", q.getChannel());
        query.setParameter("subChannel", q.getSubChannel());
        query.setParameter("date", q.getDate());
        try {
            return query.getSingleResult();
        } catch (NoResultException e) {
        }
        return null;
    }
}
