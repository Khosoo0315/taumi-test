/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.entities.facade;

import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.transaction.Transactional;
import mn.mobicom.cib.entities.SupplyDataLog;
import mn.mobicom.cib.entities.query.SupplyDataLogQuery;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class SupplyDataLogFacade extends AbstractFacade<SupplyDataLog> {

    @PersistenceContext(unitName = "CIB.PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public SupplyDataLogFacade() {
        super(SupplyDataLog.class);
    }

    private Predicate filter(Root<SupplyDataLog> root, SupplyDataLogQuery q) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        Predicate p = cb.and();
        if (q.getChannel() != null) {
            p = cb.and(p, cb.equal(root.get("channel"), q.getChannel()));
        }
        if (q.getRegNo() != null) {
            p = cb.and(p, cb.equal(root.get("regNo"), q.getRegNo()));
        }
        return p;
    }

    @Transactional
    public void whenNotConfigured_ThenSendsInsertsSeparately(SupplyDataLog dataLog) {
        for (int i = 0; i < 100; i++) {
            em.persist(dataLog);
        }
        em.flush();
    }

    public List<SupplyDataLog> getCheckDataLogList(SupplyDataLogQuery q) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<SupplyDataLog> cq = cb.createQuery(SupplyDataLog.class);
        Root<SupplyDataLog> root = cq.from(SupplyDataLog.class);
        cq.select(root);
        cq.where(filter(root, q));
        cq.orderBy(sort(root, q.getSort()));
        TypedQuery<SupplyDataLog> query = em.createQuery(cq);
        if (q.getOffset() != null) {
            query.setFirstResult(q.getOffset());
        }
        if (q.getLimit() != null) {
            query.setMaxResults(q.getLimit());
        }
        return query.getResultList();
    }

    public SupplyDataLog getCheckDataLog(SupplyDataLogQuery q) {
        SupplyDataLog rs = new SupplyDataLog();
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<SupplyDataLog> cq = cb.createQuery(SupplyDataLog.class);
        Root<SupplyDataLog> root = cq.from(SupplyDataLog.class);
        cq.select(root);
        cq.where(filter(root, q));
        TypedQuery<SupplyDataLog> query = em.createQuery(cq);
        query.setFirstResult(0);
        query.setMaxResults(1);
        List<SupplyDataLog> result = query.getResultList();
        if (!result.isEmpty()) {
            rs = result.get(0);
        }
        return rs;
    }
}
