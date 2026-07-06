package mn.mobicom.cib.helper;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.client.ClientResponseFilter;
import javax.ws.rs.core.MultivaluedMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author Maagaa
 */
public class ClientFilter implements ClientRequestFilter, ClientResponseFilter {

   private static final Logger LOGGER = LogManager.getLogger(ClientFilter.class);

    @Override
    public void filter(ClientRequestContext requestContext) {
        MultivaluedMap<String, Object> headers = requestContext.getHeaders();
        headers.putSingle("Connection", "close");
        requestContext.setProperty(RequestAttribute.REQDATE, System.currentTimeMillis());
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("ClientReq: {} {}", requestContext.getMethod(), requestContext.getUri().toString());
        }
    }

    @Override
    public void filter(ClientRequestContext requestContext, ClientResponseContext responseContext) {
        if (LOGGER.isDebugEnabled()) {
            long execTime = -1;
            if (requestContext.getProperty(RequestAttribute.REQDATE) != null) {
                execTime = System.currentTimeMillis() - (long) requestContext.getProperty(RequestAttribute.REQDATE);
            }

            LOGGER.debug("ClientRes: status {}, {}ms", responseContext.getStatus(), execTime);

            if (responseContext.hasEntity()) {
                try {
                    if (responseContext.hasEntity()) {
                        InputStream inputStream = responseContext.getEntityStream();
                        if (!inputStream.markSupported()) {
                            inputStream = new BufferedInputStream(inputStream);
                            responseContext.setEntityStream(inputStream);
                        }
                        LOGGER.debug("ClientResBody: \n{}", Utils.readStreamAndReset(inputStream, 12));
                    }
                } catch (IOException ex) {
                    LOGGER.error("can't read client input stream", ex);
                }
            }
        }
    }

}
