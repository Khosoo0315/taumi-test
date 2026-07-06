/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.client.TitanSupplyClient;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.db.clone.MiddleManUpdate;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import mn.mobicom.cib.dto.LoginReq;
import mn.mobicom.cib.dto.LoginRes;
import mn.mobicom.cib.entities.SupplyDataLog;
import mn.mobicom.cib.entities.facade.SupplyDataLogFacade;
import mn.mobicom.cib.helper.ExceptionWrapper;
import mn.mobicom.cib.helper.JsonObjectMapper;
import mn.mobicom.cib.supply.dto.Cust;
import mn.mobicom.cib.supply.dto.Data;
import mn.mobicom.cib.supply.dto.LsDto;
import mn.mobicom.cib.supply.dto.NrsDto;
import mn.mobicom.cib.supply.dto.RcvDto;
import mn.mobicom.cib.supply.dto.SupplyReq;
import mn.mobicom.cib.supply.dto.SupplyRes;
import mn.mobicom.cib.supply.dto.TxnDto;
import mn.mobicom.cib.titan.dto.TitanTokenConfDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class SupplySenderService {

    static private final Logger logger = LogManager.getLogger(CibService.class);
    @EJB
    private ConfigController cfg;

    @EJB
    private TitanSupplyClient titanSupplyClient;

    @EJB
    private SupplyDataLogFacade supplyDataLogFacade;

    @EJB
    private SupplyRequestBuilder supplyRequestBuilder;

    @EJB
    private RedisService redisService;

    @EJB
    private MiddleManUpdate middleManUpdate;
    public static List<TitanTokenConfDto> channelsConf;

    public void batchNewLeasingChunk(List<CustomerData> items, String channel, List<CustomerData> newLeasingSheet3) throws Exception {
        List<Data> dataList = new LinkedList<>();
        SupplyRes res = null;
        if (items == null) {
            throw new Exception("items is null");
        }
        if (channelsConf == null) {
            readConfigList();
        }
        logger.debug("items size : " + items.size());

        for (CustomerData customerData : items) {
            try {
                dataList.addAll(supplyRequestDtoBuilder(customerData, false, false, true, newLeasingSheet3));
            } catch (ParseException | NumberFormatException e) {
                logger.error(e);
            }
        }
        SupplyReq req = supplyRequestBuilder(dataList);
        res = sentTitanSuppyRequest(req, redisService.redisCheckToken(channel), channel);
        if (res.success) {
            try {
                insertData(req, res, channel, req.datapack_no, "NEW_LEASING", req.data.size());
            } catch (ParseException e) {
                logger.error(e.getMessage());
            }
            try {
                updateDBCloneDataLeasingNew(res, items);
            } catch (Exception e) {
                logger.error("update data error :" + e.getMessage());
            }
        }
    }

    public void batchPaymentReceivableChunk(List<CustomerData> items, String channel) throws Exception {
        List<Data> dataList = new LinkedList<>();
        SupplyRes res = null;
        if (items == null) {
            throw new Exception("items is null");
        }
        if (channelsConf == null) {
            readConfigList();
        }
        logger.debug("items size : " + items.size());

        for (CustomerData customerData : items) {
            try {
                dataList.addAll(supplyRequestDtoBuilder(customerData, true, true, false, null));

            } catch (ParseException e) {
                logger.error(e);
            }
        }
        SupplyReq req = supplyRequestBuilder(dataList);
        res = sentTitanSuppyRequest(req, redisService.redisCheckToken(channel), channel);
        if (res.success) {
            try {
                insertData(req, res, channel, req.datapack_no, "PAYMENT_RECEIVABLE", req.data.size());
            } catch (ParseException e) {
                logger.error(e.getMessage());
            }
            try {
                updateDBCloneDataReceivablePaymnet(res, items);
            } catch (Exception e) {
                logger.error("update data error :" + e.getMessage());
            }
        }
    }

    public void batchNewReceivableChunk(List<CustomerData> items, String channel) throws Exception {
        List<Data> dataList = new LinkedList<>();
        SupplyRes res = null;
        if (items == null) {
            throw new Exception("items is null");
        }
        if (channelsConf == null) {
            readConfigList();
        }
        logger.debug("items size : " + items.size());

        for (CustomerData customerData : items) {
            try {
                dataList.addAll(supplyRequestDtoBuilder(customerData, true, false, false, null));
            } catch (ParseException e) {
                logger.error(e);
            }
        }
        SupplyReq req = supplyRequestBuilder(dataList);
        res = sentTitanSuppyRequest(req, redisService.redisCheckToken(channel), channel);
        if (res.success) {
            try {
                insertData(req, res, channel, req.datapack_no, "NEW_RECEIVABLE", req.data.size());
            } catch (ParseException e) {
                logger.error(e.getMessage());
            }
            try {
                updateDBCloneDataReceivableNew(res, items);
            } catch (Exception e) {
                logger.error("update data error :" + e.getMessage());
            }
        }
    }

    public void batchClassChangeReceivableChunk(List<CustomerData> items, String channel) throws Exception {
        List<Data> dataList = new LinkedList<>();
        SupplyRes res = null;
        if (items == null) {
            throw new Exception("items is null");
        }
        if (channelsConf == null) {
            readConfigList();
        }
        logger.debug("items size : " + items.size());

        for (CustomerData customerData : items) {
            try {
                dataList.addAll(supplyRequestDtoBuilder(customerData, true, false, false, null));

            } catch (ParseException e) {
                logger.error(e);
            }
        }
        SupplyReq req = supplyRequestBuilder(dataList);
        res = sentTitanSuppyRequest(req, redisService.redisCheckToken(channel), channel);
        if (res.success) {
            try {
                insertData(req, res, channel, req.datapack_no, "CLASS_CHANGE_RECEIVABLE", req.data.size());
            } catch (ParseException e) {
                logger.error(e.getMessage());
            }
            try {
                updateDBCloneDataReceivableClassChange(res, items);
            } catch (Exception e) {
                logger.error("update data error :" + e.getMessage());
            }

        }
    }

    public void batchClassChangeLeasingChunk(List<CustomerData> items, String channel) throws Exception {
        List<Data> dataList = new LinkedList<>();
        SupplyRes res = null;
        if (items == null) {
            throw new Exception("items is null");
        }
        if (channelsConf == null) {
            readConfigList();
        }
        logger.debug("items size : " + items.size());

        for (CustomerData customerData : items) {
            try {
                dataList.addAll(supplyRequestDtoBuilder(customerData, false, false, false, null));

            } catch (ParseException e) {
                logger.error(e);
            }
        }
        SupplyReq req = supplyRequestBuilder(dataList);
        res = sentTitanSuppyRequest(req, redisService.redisCheckToken(channel), channel);
        if (res.success) {
            try {
                insertData(req, res, channel, req.datapack_no, "CLASS_CHANGE_LEASING", req.data.size());
            } catch (ParseException e) {
                logger.error(e.getMessage());
            }
            try {
                updateDBCloneDataLeasingClassChange(res, items);
            } catch (Exception e) {
                logger.error("update data error :" + e.getMessage());
            }
        }
    }

    public void batchPaymentLeasingChunk(List<CustomerData> items, String channel) throws Exception {
        List<Data> dataList = new LinkedList<>();
        SupplyRes res = null;
        if (items == null) {
            throw new Exception("items is null");
        }
        if (channelsConf == null) {
            readConfigList();
        }
        logger.debug("items size : " + items.size());

        for (CustomerData customerData : items) {
            try {
                dataList.addAll(supplyRequestDtoBuilder(customerData, false, true, false, null));

            } catch (ParseException e) {
                logger.error(e);
            }
        }
        SupplyReq req = supplyRequestBuilder(dataList);
        res = sentTitanSuppyRequest(req, redisService.redisCheckToken(channel), channel);
        if (res.success) {
            try {
                insertData(req, res, channel, req.datapack_no, "PAYMENT_LEASING", req.data.size());
            } catch (ParseException e) {
                logger.error(e.getMessage());
            }
            try {
                updateDBCloneDataLeasingPayment(res, items);
            } catch (Exception e) {
                logger.error("update data error :" + e.getMessage());
            }
        }
    }

    public List<Data> supplyRequestDtoBuilder(CustomerData cusData, boolean rec, boolean txn, boolean nrs, List<CustomerData> customerDatasNewLeasing) throws ParseException {
        List<Data> dataList = new LinkedList<>();
        Data dataDto = new Data();
        Cust custDto = new Cust();
        custDto = supplyRequestBuilder.custBuilder(cusData);
        dataDto.cust = custDto;

        if (rec) {
            RcvDto rcvDto = new RcvDto();
            rcvDto = supplyRequestBuilder.receivableDtoBuilder(cusData);
            dataDto.rcv = rcvDto;
        } else {
            LsDto lsDto = new LsDto();
            lsDto = supplyRequestBuilder.leasingDtoBuilder(cusData);
            dataDto.ls = lsDto;

        }
        if (txn) {
            List<TxnDto> txnList = new LinkedList<>();
            TxnDto txnDto = new TxnDto();
            txnDto = supplyRequestBuilder.paymentDtoBuilder(cusData);
            txnList.add(txnDto);
            dataDto.txn = txnList;

        }
        if (nrs) {
            int itmno = 1;
            NrsDto nrsDto = new NrsDto();
            List<NrsDto> nrsList = new LinkedList<>();
            for (CustomerData cusDataNrs : customerDatasNewLeasing) {
                if (cusData.customerCode.equals(cusDataNrs.customerCode)) {
                    nrsDto = supplyRequestBuilder.nrsDtoBuilder(cusDataNrs, itmno, cusData.branchCode);
                    itmno++;
                    nrsList.add(nrsDto);
                }
            }
            dataDto.nrs = nrsList;
        }
        dataList.add(dataDto);
        return dataList;
    }

    public SupplyRes sentTitanSuppyRequest(SupplyReq req, String token, String channel) {
        SupplyRes res = null;
        if (!req.data.isEmpty()) {
            try {
                res = titanSupplyClient.supplyInfo(req, token);
            } catch (Exception e) {
                logger.error(e);
            }
            if (res != null) {
                if (res.responsemsg != null) {
                    if (res.responsemsg.equals("Unauthorized")) {
                        String checkToken = reloadRedisToken(channel);
                        try {
                            res = titanSupplyClient.supplyInfo(req, checkToken);
                        } catch (Exception e) {
                            logger.error(e.getMessage());
                        }
                    }
                }
            }
        } else {
            logger.debug("sent data not found");
        }
        return res;
    }

    public void insertData(SupplyReq req, SupplyRes res, String channel, String dataPackageNo, String supplyReqType, Integer datapackageSize) throws ParseException {

        SupplyDataLog dataLog = new SupplyDataLog();
        dataLog.setDatapackageNo(dataPackageNo);
        dataLog.setChannel(channel);
        dataLog.setCreateDate(new Date());
        dataLog.setType(supplyReqType);
        dataLog.setTitanRequest(JsonObjectMapper.format(req));
        dataLog.setTitanResponse(JsonObjectMapper.format(res));
        dataLog.setDatapackageSize(datapackageSize);
        try {
            supplyDataLogFacade.createSafe(dataLog);
        } catch (ExceptionWrapper e) {
            logger.error(e.getMessage());
        }
    }

    public void updateDBCloneDataReceivablePaymnet(SupplyRes res, List<CustomerData> customerDatas) {

        for (CustomerData customerData : customerDatas) {
            for (SupplyRes.Response resp : res.response) {
                for (mn.mobicom.cib.supply.dto.SupplyRes.Response.Cust custDto : resp.cust) {
                    if (resp.rcv != null) {
                        for (SupplyRes.Response.Rcv rcvDto : resp.rcv) {
                            if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                                if (rcvDto.success) {
                                    middleManUpdate.updateDBReceivable(customerData, true, rcvDto.loan_code, rcvDto.errors);
                                } else {
                                    middleManUpdate.updateDBReceivable(customerData, false, rcvDto.loan_code, rcvDto.errors);
                                }
                            }
                        }
                    } else {
                        if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                            if (custDto.success) {
                                middleManUpdate.updateDBReceivable(customerData, true, null, custDto.errors);
                            } else {
                                middleManUpdate.updateDBReceivable(customerData, false, null, custDto.errors);
                            }
                        }
                    }
                }
            }
        }
    }

    public void updateDBCloneDataLeasingNew(SupplyRes res, List<CustomerData> customerDatas) {

        for (CustomerData customerData : customerDatas) {
            for (SupplyRes.Response resp : res.response) {
                for (mn.mobicom.cib.supply.dto.SupplyRes.Response.Cust custDto : resp.cust) {
                    if (resp.ls != null) {
                        for (SupplyRes.Response.Ls lsDto : resp.ls) {
                            if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                                if (lsDto.success) {
                                    middleManUpdate.updateDBLeasing(customerData, true, lsDto.loan_code, lsDto.errors);
                                } else {
                                    middleManUpdate.updateDBLeasing(customerData, false, lsDto.loan_code, lsDto.errors);
                                }
                            }
                        }
                    } else {
                        if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                            if (custDto.success) {
                                middleManUpdate.updateDBLeasing(customerData, true, null, custDto.errors);
                            } else {
                                middleManUpdate.updateDBLeasing(customerData, false, null, custDto.errors);
                            }
                        }
                    }
                }
            }
        }
    }

    public void updateDBCloneDataReceivableNew(SupplyRes res, List<CustomerData> customerDatas) {

        for (CustomerData customerData : customerDatas) {
            for (SupplyRes.Response resp : res.response) {
                for (mn.mobicom.cib.supply.dto.SupplyRes.Response.Cust custDto : resp.cust) {
                    if (resp.rcv != null) {
                        for (SupplyRes.Response.Rcv rcvDto : resp.rcv) {
                            if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                                if (rcvDto.success) {
                                    middleManUpdate.updateDBReceivable(customerData, true, rcvDto.loan_code, rcvDto.errors);
                                } else {
                                    middleManUpdate.updateDBReceivable(customerData, false, rcvDto.loan_code, rcvDto.errors);
                                }
                            }
                        }
                    } else {
                        if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                            if (custDto.success) {
                                middleManUpdate.updateDBReceivable(customerData, true, null, custDto.errors);
                            } else {
                                middleManUpdate.updateDBReceivable(customerData, false, null, custDto.errors);
                            }
                        }
                    }
                }
            }
        }
    }

    public void updateDBCloneDataReceivableClassChange(SupplyRes res, List<CustomerData> customerDatas) {

        for (CustomerData customerData : customerDatas) {
            for (SupplyRes.Response resp : res.response) {
                for (mn.mobicom.cib.supply.dto.SupplyRes.Response.Cust custDto : resp.cust) {
                    if (resp.rcv != null) {
                        for (SupplyRes.Response.Rcv rcvDto : resp.rcv) {
                            if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                                if (rcvDto.success) {
                                    middleManUpdate.updateDBReceivable(customerData, true, rcvDto.loan_code, rcvDto.errors);
                                } else {
                                    middleManUpdate.updateDBReceivable(customerData, false, rcvDto.loan_code, rcvDto.errors);
                                }
                            }
                        }
                    } else {
                        if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                            if (custDto.success) {
                                middleManUpdate.updateDBReceivable(customerData, true, null, custDto.errors);
                            } else {
                                middleManUpdate.updateDBReceivable(customerData, false, null, custDto.errors);
                            }
                        }
                    }
                }
            }
        }
    }

    public void updateDBCloneDataLeasingClassChange(SupplyRes res, List<CustomerData> customerDatas) {

        for (CustomerData customerData : customerDatas) {
            for (SupplyRes.Response resp : res.response) {
                for (mn.mobicom.cib.supply.dto.SupplyRes.Response.Cust custDto : resp.cust) {
                    if (resp.ls != null) {
                        for (SupplyRes.Response.Ls lsDto : resp.ls) {
                            if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                                if (lsDto.success) {
                                    middleManUpdate.updateDBLeasing(customerData, true, lsDto.loan_code, lsDto.errors);
                                } else {
                                    middleManUpdate.updateDBLeasing(customerData, false, lsDto.loan_code, lsDto.errors);
                                }
                            }
                        }
                    } else {
                        if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                            if (custDto.success) {
                                middleManUpdate.updateDBLeasing(customerData, true, null, custDto.errors);
                            } else {
                                middleManUpdate.updateDBLeasing(customerData, false, null, custDto.errors);
                            }
                        }
                    }
                }
            }
        }
    }

    public void updateDBCloneDataLeasingPayment(SupplyRes res, List<CustomerData> customerDatas) {

        for (CustomerData customerData : customerDatas) {
            for (SupplyRes.Response resp : res.response) {
                for (mn.mobicom.cib.supply.dto.SupplyRes.Response.Cust custDto : resp.cust) {
                    if (resp.ls != null) {
                        for (SupplyRes.Response.Ls lsDto : resp.ls) {
                            if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                                if (lsDto.success) {
                                    middleManUpdate.updateDBLeasing(customerData, true, lsDto.loan_code, lsDto.errors);
                                } else {
                                    middleManUpdate.updateDBLeasing(customerData, false, lsDto.loan_code, lsDto.errors);
                                }
                            }
                        }
                    } else {
                        if (customerData.regNo.toUpperCase().equals(custDto.reg_no.toUpperCase())) {
                            if (custDto.success) {
                                middleManUpdate.updateDBLeasing(customerData, true, null, custDto.errors);
                            } else {
                                middleManUpdate.updateDBLeasing(customerData, false, null, custDto.errors);
                            }
                        }
                    }
                }
            }
        }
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
                    loginRes = titanSupplyClient.getBearerToken(loginReq);
                } catch (Exception e) {
                    logger.error("Token request exception", e);
                }
                logger.debug("reload token map channel : " + channel);
                token = map.bearerToken = "Bearer " + loginRes.getToken();
            }
        }
        return token;
    }

    public String reloadRedisToken(String channel) {
        String token = null;
        if (channelsConf == null) {
            readConfigList();
        }
        for (TitanTokenConfDto map : channelsConf) {
            if (map.channel.equals(channel)) {
                LoginReq loginReq = new LoginReq(map.username, map.password);
                LoginRes loginRes = new LoginRes();
                try {
                    loginRes = titanSupplyClient.getBearerToken(loginReq);
                } catch (Exception e) {
                    logger.error("Token request exception", e);
                }
                logger.debug("reload token map channel : " + channel);
                token = map.bearerToken = "Bearer " + loginRes.getToken();
            }
        }
        try {
            redisService.redisCreateToken(token, channel);

        } catch (Exception e) {
            logger.error(e);
        }
        return token;
    }

    public void readConfigList() {
        Type listType = new TypeToken<List<TitanTokenConfDto>>() {
        }.getType();
        channelsConf = new Gson().fromJson(cfg.getString("MERCHANT_CONF"), listType);
    }

    public String getToken(String channel) {
        String token = null;
        for (TitanTokenConfDto merch : channelsConf) {
            if (merch.channel.equals(channel)) {
                if (merch.bearerToken == null) {
                    reloadToken(channel);
                }
                token = merch.bearerToken;
                logger.debug("token : " + token);
            }
        }
        return token;
    }

    public SupplyReq supplyRequestBuilder(List<Data> dataList) {

        SupplyReq req = new SupplyReq();
        String packageNo = String.valueOf(System.currentTimeMillis() + Math.abs(ThreadLocalRandom.current().nextInt(99999)));
        req.datapack_no = packageNo;
        req.data = dataList;
        return req;
    }
}
