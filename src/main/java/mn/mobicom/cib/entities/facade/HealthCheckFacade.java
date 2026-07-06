/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.entities.facade;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

/**
 *
 * @author tuguldur.e
 */
@Stateless
public class HealthCheckFacade {

    @PersistenceContext(unitName = "CIB.PU")
    private EntityManager em;

    public boolean isDatabaseHealthy() {
        try {
            Query q = em.createNativeQuery("SELECT 1");
            Object result = q.getSingleResult();
            return result != null;
        } catch (Exception e) {
            return false;
        }
    }
}
