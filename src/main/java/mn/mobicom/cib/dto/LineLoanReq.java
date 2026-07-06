/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;
import java.util.List;
import mn.mobicom.cib.supply.dto.LineReq;
import mn.mobicom.cib.supply.dto.TxnReq;

/**
 *
 * @author mendbayar.ba
 */
public class LineLoanReq {

    private LineReq line;
    private List<TxnReq> txn;
    private String action;
    private String regNo;
    private String customerName;
    private String customerLastName;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date birthDate;
    private String address;

    public LineReq getLine() {
        return line;
    }

    public void setLine(LineReq line) {
        this.line = line;
    }

    public List<TxnReq> getTxn() {
        return txn;
    }

    public void setTxn(List<TxnReq> txn) {
        this.txn = txn;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerLastName() {
        return customerLastName;
    }

    public void setCustomerLastName(String customerLastName) {
        this.customerLastName = customerLastName;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

}
