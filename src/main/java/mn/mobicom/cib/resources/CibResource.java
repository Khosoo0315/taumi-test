/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.resources;

import javax.ejb.EJB;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import mn.mobicom.cib.client.MiddleManClient;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.db.clone.Config;
import mn.mobicom.cib.dto.ApiResponse;
import mn.mobicom.cib.dto.CheckUserDataRes;
import mn.mobicom.cib.dto.InquiryListReq;
import mn.mobicom.cib.exception.ApiException;
import mn.mobicom.cib.inquire.dto.InquiryRes;
import mn.mobicom.cib.middleman.dto.Customer;
import mn.mobicom.cib.middleman.dto.LeasingClassChange;
import mn.mobicom.cib.middleman.dto.LeasingClassChangeReq;
import mn.mobicom.cib.service.BatchWorkerService;
import mn.mobicom.cib.service.CibService;
import mn.mobicom.cib.service.RedisService;
import mn.mobicom.cib.service.SupplySenderService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Path("titan")
public class CibResource {

    static private final Logger logger = LogManager.getLogger();

    @EJB
    private CibService cibService;
    @EJB
    private RedisService redisService;
    @EJB
    private BatchWorkerService batchWorkerService;
    @EJB
    private SupplySenderService supplySenderService;
    @EJB
    private MiddleManClient middleManClient;
    @EJB
    private ConfigController cfg;

    @GET
    @Path("/inquiry")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public ApiResponse<CheckUserDataRes> getInguiry(@HeaderParam("Channel") String channel,
            @HeaderParam("S-Channel") String subChannel,
            @QueryParam("regNo") String regNo,
            @HeaderParam("Accept-Language") String language) throws ApiException {
        CheckUserDataRes resp = cibService.getUserData(channel, subChannel, regNo);
        logger.debug("channel : " + channel);
        logger.debug("s-channel : " + subChannel);
        return new ApiResponse<>(resp);
    }

    @GET
    @Path("/inquiry/list")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public ApiResponse<CheckUserDataRes> getListInquiry(@HeaderParam("Channel") String channel,
            @HeaderParam("S-Channel") String subChannel,
            @QueryParam("regNo") String regNo,
            @HeaderParam("Accept-Language") String language) throws ApiException {
        logger.debug("channel : " + channel);
        logger.debug("s-channel : " + subChannel);
        CheckUserDataRes res = cibService.getUserDataList(channel, subChannel, regNo);
        return new ApiResponse<>(res);
    }

    @POST
    @Path("/inquiry/list/v2")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public ApiResponse<InquiryRes> getListInquiryV2(@HeaderParam("Channel") @NotNull String channel,
            @HeaderParam("S-Channel") @NotNull String subChannel,
            InquiryListReq req) {
        logger.debug("channel : " + channel);
        logger.debug("s-channel : " + subChannel);
        InquiryRes res = cibService.getInquiryList(channel, req.getRegNo(), subChannel);
        return new ApiResponse<>(res);
    }

    @GET
    @Path("/supply/MC")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public void supplyMC(@HeaderParam("Channel") String channel,
            @QueryParam("type") int type) {
        String configFileName = System.getProperty("cib.config.path") + "/config.properties";
        Config.loadConfig(configFileName);
        if (channel == null) {
            throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, "channel is null");
        }
        String token = null;
        try {
            token = redisService.redisCheckToken(channel);
        } catch (Exception e) {
            logger.error(e);
        }
        if (token == null) {
            supplySenderService.reloadRedisToken(channel);
        }
        switch (type) {
            case 1:
                batchWorkerService.doBatchNewLeasing(channel);
                break;
            case 2:
                batchWorkerService.doBatchNewReceivable(channel);
                break;
            case 3:
                batchWorkerService.doBatchPaymentLeasing(channel);
                break;
            case 4:
                batchWorkerService.doBatchClassChangeLeasing(channel);
                break;
            case 5:
                batchWorkerService.doBatchPaymentReceivable(channel);
                break;
            case 6:
                batchWorkerService.doBatchClassChangeReceivable(channel);
                break;
            default:
                break;
        }

    }

    @GET
    @Path("/test")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public void test() {
        LeasingClassChange res = new LeasingClassChange();
        LeasingClassChangeReq req = new LeasingClassChangeReq();
        req.setStatus("1");
        req.setAppStatus("0");
        req.setOffset("5");
        req.setFetch("10");
        res = middleManClient.leasingClassChangeDatas(req);
        for (Customer cu : res.customers.customer) {
            logger.debug(cu.regNo);
        }

    }

    @GET
    @Path("/reload")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public boolean configReloader() {
        logger.info("Config reloaded");
        try {
            cfg.reload();
            return true;
        } catch (Exception e) {
            logger.error("Loading config failed", e);
        }
        return false;
    }
}
