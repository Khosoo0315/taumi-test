/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.helper;

import java.io.IOException;
import java.util.UUID;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.ext.Provider;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

/**
 *
 * @author LMO
 */
@PreMatching
@Provider
public class RequestFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = LogManager.getLogger(RequestFilter.class);

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String lang = requestContext.getHeaderString(HttpHeaders.ACCEPT_LANGUAGE);
        ThreadContext.put("lang", lang);
        String uuid = UUID.randomUUID().toString();
        String initReqId = requestContext.getHeaderString("X-Request-ID");
        if (initReqId != null) {
            uuid = uuid + "." + initReqId;
        }
        requestContext.setProperty(RequestAttribute.REQID, uuid);
        ThreadContext.put("requestId", uuid);
        if (LOGGER.isDebugEnabled()) {
            requestContext.setProperty(RequestAttribute.REQDATE, System.currentTimeMillis());
            String query = requestContext.getUriInfo().getRequestUri().getQuery();
            LOGGER.debug("********HTTP REQ: {} {}", requestContext.getMethod(), requestContext.getUriInfo().getRequestUri().getPath() + ((query != null && !query.isEmpty()) ? ("?" + query) : "") + " " + requestContext.getLength());
        }
    }

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) throws IOException {

        String uuid = (String) req.getProperty(RequestAttribute.REQID);
        res.getHeaders().putSingle("X-Request-Id", uuid);
        if (LOGGER.isDebugEnabled()) {
            long execTime = -1;
            if (req.getProperty(RequestAttribute.REQDATE) != null) {
                execTime = System.currentTimeMillis() - (long) req.getProperty(RequestAttribute.REQDATE);
            }
            LOGGER.debug("HTTP RES: status {}, {} ms", res.getStatus(), execTime);
        }
    }

}
