/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.resources;

import javax.ejb.EJB;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import mn.mobicom.cib.entities.facade.HealthCheckFacade;

/**
 *
 * @author tuguldur.e
 */
@Path("healthcheck")
public class HealthCheckResource {

    @EJB
    private HealthCheckFacade healthCheckFacade;

    @GET
    @Path("/db")
    @Produces(MediaType.APPLICATION_JSON)
    public String healthCheckDb() throws Exception {
        boolean healthy = healthCheckFacade.isDatabaseHealthy();
        if (healthy) {
            return "Database connection is healthy.";
        } else {
            throw new Exception("Database connection failed.");
        }
    }

}
