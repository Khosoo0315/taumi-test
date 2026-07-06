/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.service;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import mn.mobicom.cib.client.lib.RedisDB;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.dto.CheckUserDataRes;
import mn.mobicom.cib.dto.LoginRes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class RedisService {

    private static final Logger logger = LogManager.getLogger();

    @EJB
    ConfigController cfg;

    public RedisDB REDIS;

    public RedisService() {
        try {
            //10.130.3.12 test // 10.130.3.10 real 
            REDIS = new RedisDB("10.130.3.10", 6379, 1000, "ChangeMe", "CIB");
        } catch (Exception e) {
            logger.error("Redis connection failed, ", e);
        }
    }

    public CheckUserDataRes checkForDuplicateRegNo(String regNo, String channel, String subChannel, boolean checkList) throws Exception {
        String key = null;
        if (checkList) {
            key = channel + "_" + subChannel + "_" + regNo + "_" + "listed";
        } else {
            key = channel + "_" + subChannel + "_" + regNo;
        }
        CheckUserDataRes res = null;
        if (REDIS.exists(key)) {
            res = (CheckUserDataRes) REDIS.getObject(key);
            logger.debug("Found key");
        }
        return res;
    }

    public CheckUserDataRes redisCreateRegNo(String regNo, String channel, String subChannel, CheckUserDataRes checkRes, boolean checkList) throws Exception {
        String key = null;
        if (checkList) {
            key = channel + "_" + subChannel + "_" + regNo + "_" + "listed";
        } else {
            key = channel + "_" + subChannel + "_" + regNo; 
        }
        CheckUserDataRes res = null;
        REDIS.setObject(key, checkRes);
        REDIS.pexpire(key, 180000);
        logger.debug("set redis data");
        return res;
    }

    public void redisCreateToken(String token, String channel) throws Exception {
        String key = null;
        key = channel + "_" + "token"; //MOBICOM_TOKEN 
        REDIS.setObject(key, token);
        REDIS.pexpire(key, 600000);
        logger.debug("set redis data");
    }

    public String redisCheckToken(String channel) throws Exception {
        String key = null;
        key = channel + "_" + "token";
        String res = null;
        if (REDIS.exists(key)) {
            res = (String) REDIS.getObject(key);
            logger.debug(REDIS.getObject(key));
        } else {
            logger.debug("not found");
        }
        return res;
    }
}
