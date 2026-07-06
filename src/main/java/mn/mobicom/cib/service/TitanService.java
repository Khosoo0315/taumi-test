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
import mn.mobicom.cib.client.TitanClient;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.dto.LoginReq;
import mn.mobicom.cib.dto.LoginRes;
import mn.mobicom.cib.titan.dto.TitanInquiryReq;
import mn.mobicom.cib.titan.dto.TitanInquiryRes;
import mn.mobicom.cib.titan.dto.TitanTokenConfDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class TitanService {

    static private final Logger logger = LogManager.getLogger(CibService.class);

    @EJB
    private ConfigController cfg;
    @EJB
    private TitanClient titanClient;
    public static List<TitanTokenConfDto> channelsConf;

    public TitanInquiryRes getInquiry(String regNo, String channel) throws Exception {
        String token = null;
        if (channelsConf == null) {
            readConfigList();
        }
        for (TitanTokenConfDto merch : channelsConf) {
            if (merch.channel.equals(channel)) {
                if (merch.bearerToken == null) {
                    reloadToken(channel);
                }
                token = merch.bearerToken;
            }
        }
        TitanInquiryReq req = new TitanInquiryReq();
        TitanInquiryRes res;
        req.setProductno("PROD 02");
        req.setPurptypeid("01");
        req.setPurposedesc("Зээл лавлагаа авах");
        req.setAcnttypeid("02");
        req.setCustregno(regNo);
        req.setCusttypeid("01");
        res = titanClient.getInquiry(req, token);
        if (res != null) {
            logger.debug("auth : " + res.responsemsg);
            if (res.responsemsg.equals("Unauthorized")) {
                String checkToken = reloadToken(channel);
                res = titanClient.getInquiry(req, checkToken);
            } else if (!res.responsecode.equals("SR0000")) {
                throw new Exception(res.responsecode);
            }
        }

        return res;
    }

    public String reloadToken(String channel) {
        logger.debug("reload token ..");
        String token = null;
        if (channelsConf == null) {
            readConfigList();
        }
        for (TitanTokenConfDto map : channelsConf) {
            if (map.channel.equals(channel)) {
                LoginReq loginReq = new LoginReq(map.username, map.password);
                LoginRes loginRes = new LoginRes();
                try {
                    loginRes = titanClient.getBearerToken(loginReq);
                } catch (Exception e) {
                    logger.error("Token request exception", e);
                }
                logger.debug("reload token map channel : " + channel);
                token = map.bearerToken = "Bearer " + loginRes.getToken();
            }

        }
        return token;
    }

    public void readConfigList() {
        Type listType = new TypeToken<List<TitanTokenConfDto>>() {
        }.getType();
        channelsConf = new Gson().fromJson(cfg.getString("MERCHANT_CONF"), listType);
    }
}
