/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.db.clone.dto;

import java.math.BigDecimal;
import java.util.Date;

/**
 *
 * @author mendbayar.ba
 */
public class CustomerData {
    public String id;
    public String customerCode;
    public String loanDesc;
    public String bankNo;
    public String isOrg;
    public String firstName;
    public String lastName;
    public String isForeign;
    public String birthday;
    public String address;
    public String regNo;
    public String sectorCode;
    public String job;
    public String compTypeCode;
    public String compCeoFnm;
    public String compCeoLnm;
    public String compCeoIsForeign;
    public String compCeReg;
    public String branchCode;
    public BigDecimal advAmount;
    public BigDecimal balance;
    public Date expDate;
    public String currTypeCode;
    public String sectorNo;
    public BigDecimal interestPer;
    public BigDecimal commissionPer;
    public BigDecimal fee;
    public String modExpDate;
    public String classCode;
    public String approved;
    public String tranCharType;
    public String tranIntrestCharType;
    public String graLeaStartDate;
    public Date dateTopay;
    public BigDecimal graAmountTopay;
    public BigDecimal interestPay;
    public String perPaytoDate;
    public Date startDate;
    public String type;
    public String recApproved;
    public String recModExpDate;
    public String recTranCharType;
    public String recTranIntrestCharType;
    public String updateDate;
    public BigDecimal amountTopay;
    public BigDecimal recInterest;
    public String perRecTopay;

}
