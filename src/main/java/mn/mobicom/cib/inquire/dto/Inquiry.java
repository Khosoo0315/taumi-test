/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.inquire.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class Inquiry {

    private BigDecimal balance;
    private String loanType;
    private String loanClass;
    private BigDecimal advAmount;
    private String startDate;
    private String closeDate;
    private String currencyCode;
    private String clientName;
    private List<Colls> colls;

    public static class Colls {

        public String collType;
        public String regNo;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public String getLoanClass() {
        return loanClass;
    }

    public void setLoanClass(String loanClass) {
        this.loanClass = loanClass;
    }

    public BigDecimal getAdvAmount() {
        return advAmount;
    }

    public void setAdvAmount(BigDecimal advAmount) {
        this.advAmount = advAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getCloseDate() {
        return closeDate;
    }

    public void setCloseDate(String closeDate) {
        this.closeDate = closeDate;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public List<Colls> getColls() {
        return colls;
    }

    public void setColls(List<Colls> colls) {
        this.colls = colls;
    }

}
