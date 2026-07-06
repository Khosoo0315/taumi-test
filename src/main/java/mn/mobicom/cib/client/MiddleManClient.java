/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.client;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import static mn.mobicom.cib.client.TitanSupplyClient.RTO;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.exception.ApiException;
import mn.mobicom.cib.helper.ClientFilter;
import mn.mobicom.cib.helper.ClientWriterInterceptor;
import mn.mobicom.cib.helper.JacksonConfigurator;
import mn.mobicom.cib.middleman.dto.LeasingClassChangeReq;
import mn.mobicom.cib.middleman.dto.LeasingClassChange;
import mn.mobicom.cib.middleman.dto.LeasingNew;
import mn.mobicom.cib.middleman.dto.LeasingNew2;
import mn.mobicom.cib.middleman.dto.LeasingNew2Req;
import mn.mobicom.cib.middleman.dto.LeasingCustomerUpdateReq;
import mn.mobicom.cib.middleman.dto.LeasingCustomerUpdateRes;
import mn.mobicom.cib.middleman.dto.LeasingNewReq;
import mn.mobicom.cib.middleman.dto.LeasingPayment;
import mn.mobicom.cib.middleman.dto.LeasingPaymentReq;
import mn.mobicom.cib.middleman.dto.LeasingPaymentTermination;
import mn.mobicom.cib.middleman.dto.LeasingPaymentTerminationReq;
import mn.mobicom.cib.middleman.dto.ReceivableClassChangeReq;
import mn.mobicom.cib.middleman.dto.ReceivableClassChangeRes;
import mn.mobicom.cib.middleman.dto.ReceivableNewCustomerReq;
import mn.mobicom.cib.middleman.dto.ReceivableNewCustomerRes;
import mn.mobicom.cib.middleman.dto.ReceivablePayment;
import mn.mobicom.cib.middleman.dto.ReceivablePayment2;
import mn.mobicom.cib.middleman.dto.ReceivablePayment2Req;
import mn.mobicom.cib.middleman.dto.ReceivablePayment3;
import mn.mobicom.cib.middleman.dto.ReceivablePayment3Req;
import mn.mobicom.cib.middleman.dto.ReceivablePayment4Req;
import mn.mobicom.cib.middleman.dto.ReceivablePayment4Res;
import mn.mobicom.cib.middleman.dto.ReceivablePayment5Req;
import mn.mobicom.cib.middleman.dto.ReceivablePayment5Res;
import mn.mobicom.cib.middleman.dto.ReceivablePaymentReq;
import mn.mobicom.cib.middleman.dto.ReceivableUpdateReq;
import mn.mobicom.cib.middleman.dto.ReceivableUpdateRes;
import mn.mobicom.cib.service.LocaleService.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class MiddleManClient {

    public static Integer CTO = 10000;

    static final Logger logger = LogManager.getLogger(MiddleManClient.class);
    @EJB
    private ConfigController cfg;
    private Client client;
    private WebTarget target;

    @PostConstruct
    public void init() {
        try {
            ResteasyClientBuilder clientBuilder = (ResteasyClientBuilder) ResteasyClientBuilder.newBuilder();
            Class builderClass = clientBuilder.getClass();

            if (hasMethod(builderClass, "socketTimeout")) {
                clientBuilder.socketTimeout(RTO, TimeUnit.MILLISECONDS);
                logger.trace(String.format("Read timeout set by %s.%s()", builderClass.getCanonicalName(), "socketTimeout"));
            } else {
                logger.warn("No readTimeout or socketTimeout set!");
            }
            if (hasMethod(builderClass, "establishConnectionTimeout")) {
                clientBuilder.establishConnectionTimeout(CTO, TimeUnit.MILLISECONDS);
                logger.trace(String.format("Connect timeout set by %s.%s()", builderClass.getCanonicalName(), "establishConnectionTimeout"));
            } else {
                logger.warn("No connectTimeout or establishConnectionTimeout set!");
            }
            if (hasMethod(builderClass, "connectionTTL")) {
                clientBuilder.connectionTTL(30000, TimeUnit.MILLISECONDS);
                logger.trace(String.format("Connection TTL set by %s.%s()", builderClass.getCanonicalName(), "connectionTTL"));
            } else {
                logger.warn("No connectionTTL set!");
            }

            this.client = clientBuilder.build();
            this.client.register(ClientFilter.class);
            this.client.register(ClientWriterInterceptor.class);
            this.client.register(JacksonConfigurator.class);
            this.target = this.client.target(cfg.getString("MIDDLEMAN_URL"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static private boolean hasMethod(Class c, String methodName) {
        for (Method m : c.getMethods()) {
            if (m.getName().equals(methodName)) {
                return true;
            }
        }
        return false;
    }

    @PreDestroy
    public void destroy() {
        this.client.close();
    }

    public LeasingClassChange leasingClassChangeDatas(LeasingClassChangeReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        LeasingClassChange resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(LeasingClassChange.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (LeasingClassChange) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public LeasingNew leasingNewDatas(LeasingNewReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        LeasingNew resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(LeasingNew.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (LeasingNew) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public LeasingNew2 leasingNew2Datas(LeasingNew2Req req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        LeasingNew2 resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(LeasingNew2.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (LeasingNew2) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public LeasingPayment leasingPayment(LeasingPaymentReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        LeasingPayment resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(LeasingPayment.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (LeasingPayment) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public LeasingPaymentTermination leasingPaymentTermination(LeasingPaymentTerminationReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        LeasingPaymentTermination resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(LeasingPaymentTermination.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (LeasingPaymentTermination) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivableNewCustomerRes receivableNewCustomer(ReceivableNewCustomerReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivableNewCustomerRes resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivableNewCustomerRes.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivableNewCustomerRes) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivablePayment receivablePayment(ReceivablePaymentReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivablePayment resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivablePayment.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivablePayment) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivablePayment2 receivablePayment2(ReceivablePayment2Req req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivablePayment2 resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivablePayment2.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivablePayment2) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivablePayment3 receivablePayment3(ReceivablePayment3Req req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivablePayment3 resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivablePayment3.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivablePayment3) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivablePayment4Res receivablePayment4(ReceivablePayment4Req req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivablePayment4Res resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivablePayment4Res.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivablePayment4Res) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivablePayment5Res receivablePayment5(ReceivablePayment5Req req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivablePayment5Res resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivablePayment5Res.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivablePayment5Res) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivableClassChangeRes receivableClassChange(ReceivableClassChangeReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivableClassChangeRes resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivableClassChangeRes.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivableClassChangeRes) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public LeasingCustomerUpdateRes leasingCustomerUpdate(LeasingCustomerUpdateReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        LeasingCustomerUpdateRes resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(LeasingCustomerUpdateRes.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (LeasingCustomerUpdateRes) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public ReceivableUpdateRes receivableUpdate(ReceivableUpdateReq req) {
        Response response = null;
        try {
            response = this.target.request(MediaType.APPLICATION_XML)
                    .header("user", cfg.getString("MIDDLEMAN_USER"))
                    .header("password", cfg.getString("MIDDLEMAN_PASS"))
                    .post(Entity.entity(req, MediaType.APPLICATION_XML));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        ReceivableUpdateRes resp;
                        try {
                            String strRes = response.readEntity(String.class);
                            response.getStringHeaders().putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML);
                            JAXBContext jaxbContext = JAXBContext.newInstance(ReceivableUpdateRes.class);
                            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
                            StringReader reader = new StringReader(strRes);
                            resp = (ReceivableUpdateRes) unmarshaller.unmarshal(reader);
                            return resp;
                        } catch (JAXBException ex) {
                            logger.error("Postgw parse response failed", ex);
                        }
                    } else {
                        String strRes = response.readEntity(String.class);
                        logger.debug("ClientResBody:\n{}", strRes);
                    }
                case HttpServletResponse.SC_BAD_REQUEST:
                    throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "error");

                default:
                    throw new ApiException(Response.Status.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR, Message.GENERIC_ERROR);
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }

    public Object XmlToObject(String xmlString, Class c) throws JAXBException {
        Object object = null;
        try {
            byte[] bytes = xmlString.getBytes("UTF-8");
            ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
            JAXBContext context = JAXBContext.newInstance(c);
            Unmarshaller um = context.createUnmarshaller();
            object = (Object) um.unmarshal(bais);
        } catch (UnsupportedEncodingException ex) {
            //App510LogUtility.error(KEY, "UnMarshiller exception ", ex);
            throw new JAXBException(ex);
        } catch (JAXBException ex) {
            //App510LogUtility.error(KEY, "JAXBException exception ", ex);
            throw new JAXBException(ex);
        }
        return object;
    }
}
