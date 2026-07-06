/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import javax.ejb.Stateless;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import mn.mobicom.cib.supply.dto.Cust;
import mn.mobicom.cib.supply.dto.LsDto;
import mn.mobicom.cib.supply.dto.NrsDto;
import mn.mobicom.cib.supply.dto.RcvDto;
import mn.mobicom.cib.supply.dto.TxnDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class SupplyRequestBuilder {
    
    static private final Logger logger = LogManager.getLogger(SupplyRequestBuilder.class);
    public static SimpleDateFormat formatDay = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    public static SimpleDateFormat expiredDateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    public Cust custBuilder(CustomerData customerDatas) {
        Cust cust = new Cust();
        cust.inst_id = customerDatas.regNo.toUpperCase();
        cust.branch_no = customerDatas.branchCode;
        cust.cust_code = customerDatas.customerCode.toUpperCase();
        cust.cust_type = 1;
        cust.legal_status = "01";
        cust.cust_name = customerDatas.firstName;
        cust.cust_lname = customerDatas.lastName;
        cust.is_foreign = 1;
        cust.birth_date = customerDatas.birthday;
        cust.reg_no = customerDatas.regNo.toUpperCase();
        cust.dir_name = "";
        cust.dir_lname = "";
        cust.dir_citizen = 0;
        cust.dir_regno = "";
        cust.addr1 = customerDatas.address;
        List<Cust.Opers> opersList = new LinkedList();
        opersList.add(Cust.Opers.J60);
        cust.opers = opersList;
        return cust;
    }
    
    public RcvDto receivableDtoBuilder(CustomerData cusData) throws ParseException {
        RcvDto rcvDto = new RcvDto();
        rcvDto.account_no = cusData.loanDesc;
        rcvDto.branchno = cusData.branchCode;
        rcvDto.rcv_bal = cusData.balance.setScale(2, BigDecimal.ROUND_HALF_UP);
        rcvDto.rcv_amount = cusData.advAmount.setScale(2, BigDecimal.ROUND_HALF_UP);
        rcvDto.begin_date = formatDay.format(cusData.startDate);
        rcvDto.maturity_date = expiredDateFormat.format(cusData.expDate);
        rcvDto.curr_code = "MNT";
        rcvDto.rcvtype = "07";
        rcvDto.cls_code = cusData.classCode;
        rcvDto.repay_method = "04";
        rcvDto.status = 1;
        rcvDto.description = cusData.loanDesc;
        return rcvDto;
    }
    
    public LsDto leasingDtoBuilder(CustomerData cusData) throws ParseException {
        
        LsDto lsDto = new LsDto();
        lsDto.account_no = cusData.loanDesc;
        lsDto.branchno = cusData.branchCode;
        lsDto.ls_total_rc = cusData.advAmount.setScale(2, BigDecimal.ROUND_HALF_UP);
        lsDto.ls_bal = cusData.balance.setScale(2, BigDecimal.ROUND_HALF_UP);
        lsDto.begin_date = formatDay.format(cusData.startDate);
        lsDto.maturity_date = expiredDateFormat.format(cusData.expDate);
        lsDto.curr_code = "MNT";
        lsDto.purp_code = "J63";
        lsDto.int_rate = cusData.fee;
        lsDto.fee_rate = cusData.fee;
        lsDto.fee_amount = cusData.fee;
        lsDto.cls_code = cusData.classCode;
        lsDto.status = 1;
        lsDto.repay_method = "04";
        lsDto.payment_type = "04";
        lsDto.description = cusData.loanDesc;
        return lsDto;
    }
    
    public TxnDto paymentDtoBuilder(CustomerData cusData) throws ParseException {
        TxnDto txnDto = new TxnDto();
        txnDto.branchNo = cusData.branchCode;
        txnDto.jrno = cusData.loanDesc;
        txnDto.paid_amount = cusData.amountTopay.setScale(2, BigDecimal.ROUND_HALF_UP);
        txnDto.paid_date = expiredDateFormat.format(cusData.dateTopay);
        txnDto.payment_type = "MAIN";
        txnDto.itemno = 1;
        return txnDto;
    }
    
    public NrsDto nrsDtoBuilder(CustomerData cusData, int itemNo, String branchNo) throws ParseException {
        NrsDto nrsDto = new NrsDto();
        nrsDto.branchno = branchNo;
        nrsDto.pay_method = "04";
        nrsDto.pay_date = expiredDateFormat.format(cusData.dateTopay);
        nrsDto.pay_amount = cusData.amountTopay.setScale(2, BigDecimal.ROUND_HALF_UP);
        nrsDto.payment_type = "MAIN";
        nrsDto.itemno = itemNo;
        return nrsDto;
    }
}
