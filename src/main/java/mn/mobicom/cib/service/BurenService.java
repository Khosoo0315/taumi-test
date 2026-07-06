/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import mn.mobicom.cib.buren.dto.BurenInquiryReq;
import mn.mobicom.cib.buren.dto.BurenInquiryRes;
import mn.mobicom.cib.buren.dto.BurenLoginRes;
import mn.mobicom.cib.buren.dto.BurenTokenConfDto;
import mn.mobicom.cib.buren.dto.LoginReq;
import mn.mobicom.cib.client.BurenClient;
import mn.mobicom.cib.config.ConfigController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class BurenService {

    static private final Logger logger = LogManager.getLogger(CibService.class);

    @EJB
    private ConfigController cfg;
    @EJB
    private BurenClient burenClient;

    private static List<BurenTokenConfDto> channelsConf;

    public BurenInquiryRes getInguiry(String regNo, String channel) throws Exception {
        String token = null;

        if (channelsConf == null) {
            readConfigList();
        }
        for (BurenTokenConfDto merch : channelsConf) {
            if (merch.channel.equals(channel)) {
                if (merch.bearerToken == null) {
                    reloadToken(channel);
                }
                token = merch.bearerToken;
            }

        }
        BurenInquiryReq req = new BurenInquiryReq();
        req.setKeyword(regNo);
        req.setForeigncitizen(false);
        req.setReportPurpose(BurenInquiryReq.ReportPurpose.NEW_LOAN);
        req.setResultType(BurenInquiryReq.ResultType.MERGED);

        BurenInquiryRes res = null;

        res = burenClient.getBurenInquiry(req, token);
        if (res != null && res.status_code != null && res.status_code == 401) {
            String checkToken = reloadToken(channel);
            res = burenClient.getBurenInquiry(req, checkToken);
        }
        return res;
    }

    public String reloadToken(String channel) {
        logger.debug("reload token ..");
        String token = null;
        if (channelsConf == null) {
            readConfigList();
        }
        for (BurenTokenConfDto map : channelsConf) {
            if (map.channel.equals(channel)) {
                logger.debug("1 : " + map.channel);
                LoginReq req = new LoginReq();
                BurenLoginRes res = new BurenLoginRes();
                req.secretKey = map.clientSecret;
                req.client_id = map.clientId;
                try {
                    res = burenClient.getBearerToken(req);
                } catch (Exception e) {
                    logger.error("Token request exception", e);
                }
                logger.debug("reload token map channel : " + channel);
                token = map.bearerToken = res.getToken_type() + " " + res.getAccess_token();
            }
        }
        return token;
    }

    public void readConfigList() {
        Type listType = new TypeToken<List<BurenTokenConfDto>>() {
        }.getType();
        channelsConf = new Gson().fromJson(cfg.getString("BUREN_MERCHANT_CONF"), listType);
    }
}
