/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.client;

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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.dto.LoginReq;
import mn.mobicom.cib.dto.LoginRes;
import mn.mobicom.cib.helper.ClientFilter;
import mn.mobicom.cib.helper.ClientWriterInterceptor;
import mn.mobicom.cib.helper.JacksonConfigurator;
import mn.mobicom.cib.supply.dto.SupplyReq;
import mn.mobicom.cib.supply.dto.SupplyRes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class TitanSupplyClient {

    Logger logger = LogManager.getLogger();

    public static Integer RTO = 60000;
    public static Integer CTO = 10000;

    @EJB
    ConfigController cfg;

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
            this.target = this.client.target(cfg.getString("URL"));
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

    public LoginRes getBearerToken(LoginReq req) {
        LoginRes res = null;
        Response response = null;
        try {
            response = this.target.path("login")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.entity(req, MediaType.APPLICATION_JSON_TYPE));
            if (response.hasEntity()) {
                res = response.readEntity(LoginRes.class);
            } else {
                logger.info("No response from client. Done");
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
        return res;
    }

    public SupplyRes supplyInfo(SupplyReq req, String token) throws Exception {
        Response response = null;
        SupplyRes res = new SupplyRes();
        logger.debug("token client : " + token);
        try {
            response = this.target.path("uploadjson")
                    .request(MediaType.APPLICATION_JSON)
                    .header("Authorization", token)
                    .post(Entity.entity(req, MediaType.APPLICATION_JSON_TYPE));
            switch (response.getStatus()) {
                case HttpServletResponse.SC_OK:
                    if (response.hasEntity()) {
                        res = response.readEntity(SupplyRes.class);
                        return res;
                    } else {
                        throw new Exception("empty response...");
                    }
                case HttpServletResponse.SC_UNAUTHORIZED:
                    logger.debug("auth error here:");
                    if (response.hasEntity()) {
                        String ares = response.readEntity(String.class);
                        res.responsemsg = ares;
                        logger.debug("ares : " + ares);
                        return res;
                    } else {
                        throw new Exception("empty response ...");
                    }
                default:
                    String resStr = response.readEntity(String.class);
                    logger.error("Status: {}, Body: {}", response.getStatus(), resStr);
                    throw new Exception();
            }
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }
}
