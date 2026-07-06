/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ws.rs.core.Response;
import mn.mobicom.cib.buren.dto.BurenInquiryRes;
import mn.mobicom.cib.buren.dto.Inquiry.SUBMRT;
import mn.mobicom.cib.config.ConfigController;
import mn.mobicom.cib.dto.CheckUserDataRes;
import mn.mobicom.cib.dto.LoanType;
import mn.mobicom.cib.titan.dto.TitanInquiryRes;
import mn.mobicom.cib.titan.dto.TitanInquiryRes.Cust;
import mn.mobicom.cib.titan.dto.TitanInquiryRes.Inquiry;
import mn.mobicom.cib.titan.dto.TitanInquiryRes.Product;
import mn.mobicom.cib.titan.dto.TitanInquiryRes.Service;
import mn.mobicom.cib.entities.CheckUserDataLog;
import mn.mobicom.cib.entities.facade.CheckUserDataLogFacade;
import mn.mobicom.cib.entities.query.CheckUserDataLogQuery;
import mn.mobicom.cib.exception.ApiException;
import mn.mobicom.cib.helper.JsonObjectMapper;
import mn.mobicom.cib.inquire.dto.Customer;
import mn.mobicom.cib.inquire.dto.InquiryRes;
import mn.mobicom.cib.service.LocaleService.Message;
import mn.mobicom.cib.titan.dto.TitanInquiryRes.Inquiry.Colls;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class CibService {

    static private final Logger logger = LogManager.getLogger(CibService.class);

    private static final String BUREN = "BUREN";
    private static final String TITAN = "TITAN";
    private static int sainCounter = 0;
    private static int burenCounter = 0;
    @EJB
    private ConfigController cfg;

    @EJB
    private CheckUserDataLogFacade checkUserDataLogFacade;

    @EJB
    private NiceService niceService;

    @EJB
    private SmsService smsService;

    @EJB
    private RedisService redisService;

    @EJB
    private TitanService titanService;

    @EJB
    private BurenService burenService;

    public CheckUserDataRes getUserData(String channel, String subChannel, String regNo) throws ApiException {
        registerChecker(regNo);

        CheckUserDataRes resp = null;
        try {
            resp = redisService.checkForDuplicateRegNo(regNo, channel, subChannel, false);
        } catch (Exception e) {
            logger.error("Regno check redis error ", e);
        }
        if (resp != null) {
            logger.debug("getter redis data");
            return resp;
        }
        String clientType = clientHandler();
        logger.debug("clientType : " + clientType);

        InquiryRes inquiryRes = inquiryReqHandler(regNo, channel, clientType);
        if (inquiryRes.getResponsecode() != null && inquiryRes.getResponsecode().equals("419")) {
            inquiryRes = inquiryReqHandler(regNo, channel, BUREN);
            clientType = BUREN;
        } else if (inquiryRes.getResponsecode() != null && inquiryRes.getResponsecode().equals("420")) {
            inquiryRes = inquiryReqHandler(regNo, channel, TITAN);
            clientType = TITAN;
        }
        if (clientType.equals(TITAN)) {
            if (inquiryRes != null && (!inquiryRes.getResponsecode().equals("SR0000") && !inquiryRes.getResponsecode().equals("401"))) {
                Message as = new Message(inquiryRes.getResponsecode());
                throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, LocaleService.getMessage(as));
            }
        } else {
            if (inquiryRes != null && inquiryRes.getResponsecode() != null) {
                throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST, inquiryRes.getResponsemsg());
            }
        }

        if (subChannel.equals("nice")) {
            logger.debug("NICE: check status");
            try {
                resp = niceService.loanDataNiceLogic(inquiryRes);
            } catch (ApiException e) {
            }
        } else if (subChannel.equals("sms")) {
            logger.debug("SMS: check status");
            resp = smsService.loanDataSmsLogic(inquiryRes);
        }
        try {
            redisService.redisCreateRegNo(regNo, channel, subChannel, resp, false);
        } catch (Exception e) {
            logger.error("create redis data failed: ", e);
        }
        createUserDataLogEntity(channel, subChannel, regNo, inquiryRes);
        return resp;
    }

    public CheckUserDataRes getUserDataList(String channel, String subChannel, String regNo) throws ApiException {
        CheckUserDataRes resp = new CheckUserDataRes();

        registerChecker(regNo);
        String clientType = clientHandler();
        InquiryRes inquiryRes = inquiryListReqHandler(regNo, channel, clientType);
        if (inquiryRes.getResponsecode() != null && inquiryRes.getResponsecode().equals("419")) {
            inquiryRes = inquiryListReqHandler(regNo, channel, BUREN);
        } else if (inquiryRes.getResponsecode() != null && inquiryRes.getResponsecode().equals("420")) {
            inquiryRes = inquiryListReqHandler(regNo, channel, TITAN);
        }

        if (subChannel.equals("sms")) {
            logger.debug("SMS: check rule");
            resp = smsService.smsRuleCheck(inquiryRes.getTitanResponse());
            logger.debug("loan problem : " + resp.getLoanProblem());
        }
        resp.setInquiry(inquiryRes.getTitanResponse().getInquiry());
        resp.setRegNo(regNo);
        createUserDataLogEntity(channel, subChannel, regNo, inquiryRes);
        return resp;
    }

    private InquiryRes inquiryListReqHandler(String regNo, String channel, String clientType) {
        InquiryRes inquiryRes = new InquiryRes();
        TitanInquiryRes titanRes;
        if (clientType.equals(TITAN)) {
            try {
                titanRes = titanService.getInquiry(regNo, channel);
            } catch (Exception e) {
                logger.error("titan client error:" + e.getMessage());
                inquiryRes.setResponsecode("419");
                inquiryRes.setResponsemsg("titan-c lavlagaa awhad aldaa garlaa");
                return inquiryRes;
            }
            inquiryRes.setTitanResponse(titanRes);
        } else {
            BurenInquiryRes burunRes;
            try {
                burunRes = burenService.getInguiry(regNo, channel);
            } catch (Exception e) {
                logger.error("buren client error:" + e.getMessage());
                inquiryRes.setResponsecode("420");
                inquiryRes.setResponsemsg("buren-c lavlagaa awhad aldaa garlaa");
                return inquiryRes;
            }
            titanRes = burenInquiryResToTitanInquiryRes(burunRes);
            inquiryRes.setTitanResponse(titanRes);
            inquiryRes.setBurenResponse(burunRes);
        }
        return inquiryRes;
    }

    public void createUserDataLogEntity(String channel, String subChannel, String regNo, InquiryRes inquiryRes) {
        CheckUserDataLog logEntity = new CheckUserDataLog();
        logEntity.setChannel(channel);
        logEntity.setSubChannel(subChannel);
        logEntity.setRegNo(regNo);
        logEntity.setCreateDate(new Date());
        logEntity.setGwResponse(JsonObjectMapper.format(inquiryRes));
        if (inquiryRes.getBurenResponse() != null) {
            logEntity.setBurenResponse(JsonObjectMapper.format(inquiryRes.getBurenResponse()));
        } else {
            logEntity.setTitanResponse(JsonObjectMapper.format(inquiryRes.getTitanResponse()));
        }

        checkUserDataLogFacade.create(logEntity);
    }

    public String dateParse() {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.MINUTE, -3);
        Date d = c.getTime();
        String date = format.format(d);
        return date;
    }

    private InquiryRes inquiryReqHandler(String regNo, String channel, String clientType) {
        InquiryRes res = new InquiryRes();
        if (clientType.equals(TITAN)) {
            TitanInquiryRes titanRes;
            try {
                titanRes = titanService.getInquiry(regNo, channel);
            } catch (Exception e) {
                logger.error("titan client error:" + e.getMessage());
                res.setResponsecode("419");
                res.setResponsemsg("titan-c lavlagaa awhad aldaa garlaa");
                return res;
            }

            Customer customer = new Customer();
            customer.setFirstName(titanRes.getCust().cust_name);
            customer.setLastName(titanRes.getCust().cust_lname);
            customer.setAddress("");
            customer.setRegNo(titanRes.getCust().custregno);
            List<mn.mobicom.cib.inquire.dto.Inquiry> inquiryList = new ArrayList<>();
            for (mn.mobicom.cib.titan.dto.TitanInquiryRes.Inquiry titanInquiry : titanRes.getInquiry()) {
                mn.mobicom.cib.inquire.dto.Inquiry inquiry = new mn.mobicom.cib.inquire.dto.Inquiry();
                inquiry.setAdvAmount(titanInquiry.adv_amount);
                inquiry.setBalance(titanInquiry.balance);
                if (titanInquiry.closed_date != null) {
                    inquiry.setCloseDate(titanInquiry.closed_date);
                }
                if (titanInquiry.adv_date != null) {
                    inquiry.setStartDate(titanInquiry.adv_date);
                }
                inquiry.setCurrencyCode(titanInquiry.curr_code);
                inquiry.setLoanClass(titanInquiry.cls_name);
                inquiry.setLoanType(titanInquiry.dutytype);
                inquiry.setClientName(titanInquiry.clientname);
                if (titanInquiry.colls != null && !titanInquiry.colls.isEmpty()) {
                    List<mn.mobicom.cib.inquire.dto.Inquiry.Colls> colls = new ArrayList<>();
                    for (mn.mobicom.cib.titan.dto.TitanInquiryRes.Inquiry.Colls titanColl : titanInquiry.colls) {
                        mn.mobicom.cib.inquire.dto.Inquiry.Colls coll = new mn.mobicom.cib.inquire.dto.Inquiry.Colls();
                        coll.collType = titanColl.sub_coll_type;
                        coll.regNo = titanColl.coll_regno;
                        colls.add(coll);
                    }
                    inquiry.setColls(colls);
                }
                inquiryList.add(inquiry);
            }
            res.setCustomer(customer);
            res.setInquiry(inquiryList);
            res.setResponsecode(titanRes.responsecode);
            res.setResponsemsg(titanRes.responsemsg);
            res.setTitanResponse(titanRes);
        } else {
            BurenInquiryRes burenRes;
            try {
                burenRes = burenService.getInguiry(regNo, channel);
            } catch (Exception e) {
                logger.error("buren client error:" + e.getMessage());
                res.setResponsecode("420");
                res.setResponsemsg("buren-c lavlagaa awhad aldaa garlaa");
                return res;
            }
            Customer customer = new Customer();
            customer.setFirstName(burenRes.customer.firstname);
            customer.setLastName(burenRes.customer.lastname);
            customer.setAddress(burenRes.customer.address);
            customer.setRegNo(burenRes.customer.registerno);
            List<mn.mobicom.cib.inquire.dto.Inquiry> inquiryList = new ArrayList<>();
            for (mn.mobicom.cib.buren.dto.Inquiry burenInquiry : burenRes.inquiry) {
                mn.mobicom.cib.inquire.dto.Inquiry inquiry = new mn.mobicom.cib.inquire.dto.Inquiry();
                inquiry.setAdvAmount(burenInquiry.ADVAMOUNT);
                inquiry.setBalance(burenInquiry.BALANCE);
                inquiry.setCloseDate(burenInquiry.EXPDATE);
                inquiry.setStartDate(burenInquiry.STARTEDDATE);
                inquiry.setCurrencyCode(burenInquiry.CURRENCYCODE);
                inquiry.setLoanClass(burenInquiry.LOANCLASS);
                inquiry.setLoanType(burenInquiry.LOANTYPE);
                inquiry.setClientName(burenInquiry.ORGNAME);
                if (burenInquiry.SUBMRT != null && !burenInquiry.SUBMRT.isEmpty()) {
                    List<mn.mobicom.cib.inquire.dto.Inquiry.Colls> colls = new ArrayList<>();
                    for (SUBMRT submrt : burenInquiry.SUBMRT) {
                        mn.mobicom.cib.inquire.dto.Inquiry.Colls coll = new mn.mobicom.cib.inquire.dto.Inquiry.Colls();
                        coll.collType = submrt.NAME;
                        coll.regNo = submrt.NUMBER;
                        colls.add(coll);
                    }
                    inquiry.setColls(colls);
                }
                inquiryList.add(inquiry);
            }

            res.setCustomer(customer);
            res.setInquiry(inquiryList);

            if (burenRes.status_code != null) {
                res.setResponsecode(burenRes.status_code.toString());
                res.setResponsemsg(burenRes.message);
            }
            res.setBurenResponse(burenRes);

        }
        return res;
    }

    private TitanInquiryRes burenInquiryResToTitanInquiryRes(BurenInquiryRes burenRes) {
        TitanInquiryRes res = new TitanInquiryRes();
        List<Inquiry> titanInquiryList = new ArrayList<>();
        for (mn.mobicom.cib.buren.dto.Inquiry inq : burenRes.inquiry) {
            Inquiry titanInquiry = new Inquiry();
            titanInquiry.balance = inq.BALANCE;
            titanInquiry.dutytype = LoanType.findByType(inq.LOANTYPE).name();
            titanInquiry.dutytypename = inq.LOANTYPE;
            titanInquiry.adv_date = inq.STARTEDDATE != null ? inq.STARTEDDATE : null;
            titanInquiry.maturity_date = inq.EXPDATE != null ? inq.EXPDATE : null;
            titanInquiry.adv_amount = inq.ADVAMOUNT;
            titanInquiry.curr_code = inq.CURRENCYCODE;
            titanInquiry.closed_date = inq.PAID_DATE != null ? inq.PAID_DATE : null;
            titanInquiry.cls_name = inq.LOANCLASS;
            titanInquiry.clientname = inq.ORGNAME;
            titanInquiry.int_rate = inq.INTERESTINPREC != null ? inq.INTERESTINPREC.intValue() : null;
            List<Colls> coll = new ArrayList<>();
            if (inq.SUBMRT != null && !inq.SUBMRT.isEmpty()) {
                for (mn.mobicom.cib.buren.dto.Inquiry.SUBMRT submrt : inq.SUBMRT) {
                    Colls colls = new Colls();
                    colls.sub_coll_type = submrt.NAME;
                    colls.state_regno = submrt.NUMBER;
                    coll.add(colls);
                }
            } else {
                coll.add(new Colls());
            }
            titanInquiry.colls = coll;
            titanInquiryList.add(titanInquiry);
        }
        res.inquiry = titanInquiryList;
        Service service = new Service();
        service.custregno = burenRes.customer.registerno;
        res.service = service;
        return res;
    }

    //fake response
    private BurenInquiryRes burenFakeResponse() {

        BurenInquiryRes res = new BurenInquiryRes();
        res.count = 27;
        mn.mobicom.cib.buren.dto.Customer customer = new mn.mobicom.cib.buren.dto.Customer();
        customer.firstname = "МЭНДБАЯР";
        customer.lastname = "БААТАРХҮҮ";
        customer.registerno = "ШУ93041913";
        res.customer = customer;
        List<mn.mobicom.cib.buren.dto.Inquiry> inquiryList = new ArrayList<>();
        mn.mobicom.cib.buren.dto.Inquiry inquiry = new mn.mobicom.cib.buren.dto.Inquiry();
        inquiry.ROWNUM = 1;
        inquiry.LASTNAME = "БААТАРХҮҮ";
        inquiry.CUSTOMERNAME = "МЭНДБАЯР";
        inquiry.REGISTERNO = "ШУ93041913";
        inquiry.LOANTYPE = "Зээл";
        inquiry.CURRENCYCODE = "MNT";
        inquiry.ADVAMOUNT = new BigDecimal(14000000);
        inquiry.EXPDATE = "2021-10-04";
        inquiry.STARTEDDATE = "2019-05-10";
        inquiry.PAID_DATE = "2021-10-06";
        inquiry.BALANCE = new BigDecimal(0);
        inquiry.LOANCLASS = "Хэвийн";
        inquiryList.add(inquiry);
        res.inquiry = inquiryList;
        return res;
    }

    //stress test fake response
    public TitanInquiryRes stressTestReponse() {
        TitanInquiryRes res = new TitanInquiryRes();
        res.responsecode = "SR0000";
        res.responsemsg = "Амжилттай";
        Service service = new Service();
        service.clientid = "1212";
        service.productno = "PROD 01";
        service.productno = "PROD 01";
        service.purptypeid = "01";
        service.acnttypeid = "02";
        service.custregno = "ВЮ95092199";
        service.custemail = null;
        service.custphone = null;
        service.purposedesc = "Зээл лавлагаа авах";
        service.custtypeid = "01";
        service.statusid = 8;
        service.responsecode = "SR0000";
        service.responsemsg = "";
        service.created_at = "2022-10-26 14:25:27";
        service.created_by = 1640;
        service.id = new BigDecimal("100000000256353");
        service.servicecode = "vyFRzjGlm7G076klStkDnVwID5bg5G100000000256353";
        service.is_paid = 1;
        service.servicedetailcount = 16;
        service.servicedetaildate = "2022-10-26";
        service.price = new BigDecimal(0);
        service.fromaccountno = "200000000601";
        service.toaccountno = "800000000018";
        service.txndatetime = "2022-10-26 14:25:28";
        service.jrno = new BigDecimal("100000000257998");
        service.txnrescode = "1";
        res.service = service;

        Cust cust = new Cust();
        cust.custid = 1;
        cust.cust_name = "ПҮРЭВЧИНБАТ";
        cust.cust_lname = "САНЖААСҮРЭН";
        cust.cust_type = 1;
        cust.custregno = "ВЮ95092199";
        cust.cust_state_regno = "";
        cust.cust_dir_name = "";
        cust.cust_dir_lname = "";
        cust.cust_work = "";
        cust.cust_address = "";
        res.cust = cust;

        Product product = new Product();
        product.productno = "PROD 01";
        product.productname = "Стандарт лавлагаа";
        product.inquiry_typeid = "01";
        product.inquiry_typename = "Зөвхөн үндсэн үүрэг хүлээгч";
        res.product = product;

        Inquiry inquiry = new Inquiry();
        inquiry.dutytype = "LINE";
        inquiry.dutytypename = "Зээлийн шугам";
        inquiry.clientid = null;
        inquiry.clientname = "Хаан банк";
        inquiry.clientlastname = null;
        inquiry.custid = null;
        inquiry.adv_date = "2020-01-17";
        inquiry.maturity_date = "2022-01-31";
        inquiry.maturity_date2 = null;
        inquiry.adv_amount = new BigDecimal("1000");
        inquiry.balance = new BigDecimal(0);
        inquiry.curr_code = "MNT";
        inquiry.cls_code = null;
        inquiry.cls_name = "Хэвийн";
        inquiry.purp_code = null;
        inquiry.purp_name = "";
        List<Inquiry> inquiryList = new LinkedList<>();
        inquiryList.add(inquiry);
        res.inquiry = inquiryList;
        return res;
    }

    public InquiryRes getInquiryList(String channel, String regNo, String subChannel) {
        InquiryRes inquiryRes;
        registerChecker(regNo);

        inquiryRes = inquiryGwResDBChecker(channel, regNo, subChannel);
        String clientType = clientHandler();
        if (inquiryRes != null) {
            return inquiryRes;
        }
        inquiryRes = inquiryReqHandler(regNo, channel, clientType);
        if (inquiryRes.getResponsecode() != null && inquiryRes.getResponsecode().equals("419")) {
            inquiryRes = inquiryReqHandler(regNo, channel, BUREN);
        } else if (inquiryRes.getResponsecode() != null && inquiryRes.getResponsecode().equals("420")) {
            inquiryRes = inquiryReqHandler(regNo, channel, TITAN);
        }
        // prod deer neeh 
//        inquiryRes.setBurenResponse(null);
//        inquiryRes.setTitanResponse(null);
        createUserDataLogEntity(channel, subChannel, regNo, inquiryRes);
        return inquiryRes;
    }

    private void registerChecker(String regNo) {
        regNo = regNo.trim().toUpperCase();
        if (regNo.length() > 10) {
            logger.error("Register invalid length: " + regNo);
            throw new ApiException(Response.Status.NOT_FOUND, ApiException.BAD_REQUEST, String.format("Invalid format: %s", regNo));
        } else if (!regNo.matches("^.{2}\\d{8}$")) {
            logger.error("Register invalid format: " + regNo);
            throw new ApiException(Response.Status.BAD_REQUEST, ApiException.BAD_REQUEST,
                    String.format("Invalid format: %s", regNo));
        }
    }

    private InquiryRes inquiryGwResDBChecker(String channel, String regNo, String subChannel) {
        InquiryRes dbRes = null;
        Object dataLog = checkUserDataLogFacade.getCheckDataLogLastdata(new CheckUserDataLogQuery() {
            {
                this.setChannel(channel);
                this.setSubChannel(subChannel);
                this.setRegNo(regNo);
                this.setDate(dateParse());
            }
        });

        if (dataLog == null) {
            return null;
        }
        String dl = dataLog.toString();
        logger.debug("dl :" + dl);
        try {
            dbRes = JsonObjectMapper.getInstance().readValue(dl, InquiryRes.class);
        } catch (IOException e) {
            logger.debug("w ", e);
        }
        return dbRes;
    }

    private String clientHandler() {
        logger.debug("sainCounter : " + sainCounter);
        logger.debug("burenCounter :" + burenCounter);
        if (Boolean.parseBoolean(cfg.getString("HARD_TRAFFIC"))) {
            return cfg.getString("HARD_TRAFFIC_CLIENT").toUpperCase();
        }
        int sainscore = cfg.getInteger("SAINSCORE_TRAFFIC");
        int burenscore = cfg.getInteger("BURENSCORE_TRAFFIC");
        if (sainCounter < sainscore) {
            sainCounter++;
            return "TITAN";
        } else if (burenCounter < burenscore - 1) {
            burenCounter++;
            return "BUREN";
        } else {
            sainCounter = 0;
            burenCounter = 0;
            return "BUREN";
        }
    }
}
