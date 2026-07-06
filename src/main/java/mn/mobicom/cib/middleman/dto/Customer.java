/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.middleman.dto;

import java.util.Date;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author mendbayar.ba
 */
@XmlRootElement(name = "Customer")
@XmlAccessorType(XmlAccessType.FIELD)
public class Customer {

    @XmlElement(name = "ID")
    public String id;
    @XmlElement(name = "CUSTOMER_CD")
    public String customerCd;
    @XmlElement(name = "LOAN_DESC")
    public String loanDesc;
    @XmlElement(name = "FIRST_NM")
    public String firstName;
    @XmlElement(name = "LAST_NM")
    public String lastName;
    @XmlElement(name = "BIRTHDAY")
    public String birthday;
    @XmlElement(name = "ADV_AMOUNT")
    public String advAmount;
    @XmlElement(name = "BALANCE")
    public String balance;
    @XmlElement(name = "LEA_START_DATE")
    public Date leaStartDate;
    @XmlElement(name = "EXP_DATE")
    public Date expDate;
    @XmlElement(name = "MOD_EXP_DATE")
    public String modExpDate;
    @XmlElement(name = "CLASS_CD")
    public String classCd;
    @XmlElement(name = "DATE_TOPAY")
    public Date dateTopay;
    @XmlElement(name = "UPDATE_DATE")
    public String updateDate;
    @XmlElement(name = "ADDRESS")
    public String address;
    @XmlElement(name = "REG_NO")
    public String regNo;
    @XmlElement(name = "COMP_CEO_REG")
    public String compCeoReg;
    @XmlElement(name = "LEA_UPDATE_DATE")
    public String leaUpdateDate;
    @XmlElement(name = "AMOUNT_TOPAY")
    public String amountTopay;
    @XmlElement(name = "REC_START_DATE")
    public Date recStartDate;
}
