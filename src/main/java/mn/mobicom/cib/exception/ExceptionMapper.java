/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.exception;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import mn.mobicom.cib.dto.ApiResponse;
import mn.mobicom.cib.service.LocaleService.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author LMO
 */
@Provider
public class ExceptionMapper implements javax.ws.rs.ext.ExceptionMapper<Throwable> {

    Logger logger = LogManager.getLogger(ExceptionMapper.class);

    @Context
    HttpServletRequest req;

    @Context
    HttpServletResponse res;

    @Override
    public Response toResponse(Throwable e) {
        if (e instanceof ApiException) {
            ApiException re = (ApiException) e;
            if (e.getCause() != null) {
                logger.error("API error", e);
            }
            return Response.status(re.getStatus()).type(MediaType.APPLICATION_JSON).entity(new ApiResponse<>(re.getCode(), re.getMsg(), re.getResult())).build();
        } else if (e instanceof WebApplicationException) {
            logger.error("Unknown error", e);
            WebApplicationException we = (WebApplicationException) e;
            return Response.status(we.getResponse().getStatus()).type(MediaType.APPLICATION_JSON).entity(new ApiResponse<>(we.getResponse().getStatus(), null, we.getResponse().getEntity())).build();
        } else {
            logger.error("Internal error", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).type(MediaType.APPLICATION_JSON).entity(new ApiResponse<>(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), Message.GENERIC_ERROR, null)).build();
        }
    }

}
