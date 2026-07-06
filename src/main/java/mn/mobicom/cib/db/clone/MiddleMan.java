/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.db.clone;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.client.MiddleManClient;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import mn.mobicom.cib.middleman.dto.Customer;
import mn.mobicom.cib.middleman.dto.LeasingClassChangeReq;
import mn.mobicom.cib.middleman.dto.LeasingClassChange;
import mn.mobicom.cib.middleman.dto.LeasingNew;
import mn.mobicom.cib.middleman.dto.LeasingNew2;
import mn.mobicom.cib.middleman.dto.LeasingNew2Req;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class MiddleMan {

    @EJB
    private MiddleManClient middleManClient;

    static private final Logger logger = LogManager.getLogger(MiddleMan.class);

    public List<CustomerData> leasingNew(String offset, String fetch) {
        LeasingNew clientRes = new LeasingNew();
        List<CustomerData> listRes = new LinkedList<>();
        LeasingNewReq req = new LeasingNewReq();
        req.setStatus("7");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.leasingNewDatas(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = leasingNewDataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData leasingNewDataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.updateDate = cus.updateDate;
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = cus.compCeoReg;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal(cus.balance);
        cd.startDate = cus.leaStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.sectorNo = "J63";
        cd.interestPer = new BigDecimal("0");
        cd.commissionPer = new BigDecimal("0");
        cd.fee = new BigDecimal("0");
        cd.modExpDate = cus.modExpDate;
        cd.classCode = cus.classCd;
        cd.approved = "1";
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        return cd;
    }

    public List<CustomerData> leasingNew2() {
        LeasingNew2 clientRes = new LeasingNew2();
        List<CustomerData> listRes = new LinkedList<>();
        LeasingNew2Req req = new LeasingNew2Req();
        req.setStatus("7");
        req.setAppStatus("0");
        clientRes = middleManClient.leasingNew2Datas(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = leasingNew2DataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData leasingNew2DataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.customerCode = cus.customerCd;
        cd.dateTopay = cus.dateTopay;
        cd.startDate = cus.leaStartDate;
        cd.interestPay = new BigDecimal("0");
        return cd;
    }

    public List<CustomerData> leasingClassChange(String offset, String fetch) {
        LeasingClassChange clientRes = new LeasingClassChange();
        List<CustomerData> listRes = new LinkedList<>();
        LeasingClassChangeReq req = new LeasingClassChangeReq();
        req.setStatus("8");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.leasingClassChangeDatas(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = leasingClassChangeDataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData leasingClassChangeDataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal(cus.balance);
        cd.startDate = cus.leaStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.sectorCode = "S96";
        cd.interestPer = new BigDecimal("0");
        cd.commissionPer = new BigDecimal("0");
        cd.fee = new BigDecimal("0");
        cd.modExpDate = cus.modExpDate;
        cd.classCode = cus.classCd;
        cd.approved = "1";
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal("0");
        cd.interestPay = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorNo = "J63";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = null;
        cd.compCeReg = null;

        return cd;
    }

    public List<CustomerData> leasingPayment(String offset, String fetch) {
        LeasingPayment clientRes = new LeasingPayment();
        List<CustomerData> listRes = new LinkedList<>();
        LeasingPaymentReq req = new LeasingPaymentReq();
        req.setStatus("1");
        req.setAppStatus("0");
        req.setFetch(fetch);
        req.setOffset(offset);
        clientRes = middleManClient.leasingPayment(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = leasingPaymentDataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData leasingPaymentDataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal(cus.balance);
        cd.startDate = cus.leaStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.sectorNo = "J63";
        cd.interestPer = new BigDecimal("0");
        cd.commissionPer = new BigDecimal("0");
        cd.fee = new BigDecimal("0");
        cd.modExpDate = cus.modExpDate;
        cd.classCode = cus.classCd;
        cd.approved = "1";
        cd.tranCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.tranIntrestCharType = "04";
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.interestPay = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = cus.compCeoReg;
        return cd;
    }

    public List<CustomerData> leasingPaymentTermination(String offset, String fetch) {
        LeasingPaymentTermination clientRes = new LeasingPaymentTermination();
        List<CustomerData> listRes = new LinkedList<>();
        LeasingPaymentTerminationReq req = new LeasingPaymentTerminationReq();
        req.setStatus("3");
        req.setStatus2("6");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.leasingPaymentTermination(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = leasingPaymentTerminationDataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData leasingPaymentTerminationDataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal("0");
        cd.startDate = cus.leaStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.sectorNo = "J63";
        cd.interestPer = new BigDecimal("0");
        cd.commissionPer = new BigDecimal("0");
        cd.fee = new BigDecimal("0");
        cd.modExpDate = cus.modExpDate;
        cd.classCode = cus.classCd;
        cd.approved = "1";
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.interestPay = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = cus.compCeoReg;
        return cd;
    }

    public List<CustomerData> receivablePayment(String offset, String fetch) {
        ReceivablePayment clientRes = new ReceivablePayment();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivablePaymentReq req = new ReceivablePaymentReq();
        req.setStatus("2");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivablePayment(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivablePaymentDataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData receivablePaymentDataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal("0");
        cd.startDate = cus.recStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.type = "01";
        cd.classCode = "01";
        cd.approved = "1";
        cd.modExpDate = cus.modExpDate;
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.recInterest = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = null;
        return cd;
    }

    public List<CustomerData> receivablePayment2(String offset, String fetch) {
        ReceivablePayment2 clientRes = new ReceivablePayment2();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivablePayment2Req req = new ReceivablePayment2Req();
        req.setStatus("4");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivablePayment2(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivablePayment2DataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData receivablePayment2DataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal(cus.balance);
        cd.startDate = cus.recStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.type = "01";
        cd.classCode = "01";
        cd.approved = "1";
        cd.modExpDate = cus.modExpDate;
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.recInterest = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = null;
        return cd;
    }

    public List<CustomerData> receivablePayment3(String offset, String fetch) {
        ReceivablePayment3 clientRes = new ReceivablePayment3();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivablePayment3Req req = new ReceivablePayment3Req();
        req.setStatus("9");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivablePayment3(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivablePayment3DataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData receivablePayment3DataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal("0");
        cd.startDate = cus.recStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.type = "01";
        cd.classCode = "01";
        cd.approved = "1";
        cd.modExpDate = cus.modExpDate;
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.recInterest = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = null;
        return cd;
    }

    public List<CustomerData> receivablePayment4(String offset, String fetch) {
        ReceivablePayment4Res clientRes = new ReceivablePayment4Res();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivablePayment4Req req = new ReceivablePayment4Req();
        req.setStatus("7");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivablePayment4(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivablePayment3DataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    public List<CustomerData> receivablePayment5(String offset, String fetch) {
        ReceivablePayment5Res clientRes = new ReceivablePayment5Res();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivablePayment5Req req = new ReceivablePayment5Req();
        req.setStatus("8");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivablePayment5(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivablePayment5DataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData receivablePayment5DataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal(cus.balance);
        cd.startDate = cus.recStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.type = "01";
        cd.classCode = cus.classCd;
        cd.approved = "1";
        cd.modExpDate = cus.modExpDate;
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.recInterest = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = null;
        return cd;
    }

    public List<CustomerData> receivableClassChange(String offset, String fetch) {
        ReceivableClassChangeRes clientRes = new ReceivableClassChangeRes();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivableClassChangeReq req = new ReceivableClassChangeReq();
        req.setStatus("10");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivableClassChange(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivablePayment5DataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    public List<CustomerData> receivableNewCustomer(String offset, String fetch) {
        ReceivableNewCustomerRes clientRes = new ReceivableNewCustomerRes();
        List<CustomerData> listRes = new LinkedList<>();
        ReceivableNewCustomerReq req = new ReceivableNewCustomerReq();
        req.setPaymentNote("1");
        req.setAppStatus("0");
        req.setOffset(offset);
        req.setFetch(fetch);
        clientRes = middleManClient.receivableNewCustomer(req);
        if (clientRes.customers != null) {
            for (Customer customer : clientRes.customers.customer) {
                CustomerData cusData = new CustomerData();
                cusData = receivableNewCustomerDataConverter(customer);
                listRes.add(cusData);
            }
        }
        return listRes;
    }

    private static CustomerData receivableNewCustomerDataConverter(Customer cus) {
        CustomerData cd = new CustomerData();
        cd.id = cus.id;
        cd.customerCode = cus.customerCd;
        cd.loanDesc = cus.loanDesc;
        cd.bankNo = "00015mcc00";
        cd.branchCode = "00015mcc01";
        cd.isOrg = "1";
        cd.firstName = cus.firstName;
        cd.lastName = cus.lastName;
        cd.isForeign = "1";
        cd.birthday = cus.birthday;
        cd.advAmount = new BigDecimal(cus.advAmount);
        cd.balance = new BigDecimal(cus.balance);
        cd.startDate = cus.recStartDate;
        cd.expDate = cus.expDate;
        cd.currTypeCode = "MNT";
        cd.type = "01";
        cd.classCode = "01";
        cd.approved = "1";
        cd.modExpDate = cus.modExpDate;
        cd.tranCharType = "04";
        cd.tranIntrestCharType = "04";
        cd.dateTopay = cus.dateTopay;
        cd.updateDate = cus.updateDate;
        cd.amountTopay = new BigDecimal(cus.amountTopay);
        cd.recInterest = new BigDecimal("0");
        cd.address = cus.address;
        cd.regNo = cus.regNo;
        cd.sectorCode = "S96";
        cd.job = null;
        cd.compTypeCode = null;
        cd.compCeoFnm = null;
        cd.compCeoLnm = null;
        cd.compCeoIsForeign = "0";
        cd.compCeReg = null;
        return cd;
    }
}
