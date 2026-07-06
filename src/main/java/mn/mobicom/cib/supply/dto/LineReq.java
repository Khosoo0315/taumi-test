/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.supply.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.Date;
import javax.validation.constraints.NotNull;

/**
 *
 * @author mendbayar.ba
 */
public class LineReq {

    @NotNull
    private String loanContractNo;

    @NotNull
    private BigDecimal lineAmount;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;

    @NotNull
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    private BigDecimal loanInterestRate;

    private Integer lineCount;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date lineLastDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date closedDate;
    private BigDecimal rateCommitment;

    private BigDecimal feeRateLine;

    private BigDecimal feeAmountLine;

    private String lineType;

    private BigDecimal lineBalance;

    private Integer status;

    public String getLoanContractNo() {
        return loanContractNo;
    }

    public void setLoanContractNo(String loanContractNo) {
        this.loanContractNo = loanContractNo;
    }

    public BigDecimal getLineAmount() {
        return lineAmount;
    }

    public void setLineAmount(BigDecimal lineAmount) {
        this.lineAmount = lineAmount;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getLoanInterestRate() {
        return loanInterestRate;
    }

    public void setLoanInterestRate(BigDecimal loanInterestRate) {
        this.loanInterestRate = loanInterestRate;
    }

    public Integer getLineCount() {
        return lineCount;
    }

    public void setLineCount(Integer lineCount) {
        this.lineCount = lineCount;
    }

    public Date getLineLastDate() {
        return lineLastDate;
    }

    public void setLineLastDate(Date lineLastDate) {
        this.lineLastDate = lineLastDate;
    }

    public BigDecimal getRateCommitment() {
        return rateCommitment;
    }

    public void setRateCommitment(BigDecimal rateCommitment) {
        this.rateCommitment = rateCommitment;
    }

    public BigDecimal getFeeRateLine() {
        return feeRateLine;
    }

    public void setFeeRateLine(BigDecimal feeRateLine) {
        this.feeRateLine = feeRateLine;
    }

    public BigDecimal getFeeAmountLine() {
        return feeAmountLine;
    }

    public void setFeeAmountLine(BigDecimal feeAmountLine) {
        this.feeAmountLine = feeAmountLine;
    }

    public String getLineType() {
        return lineType;
    }

    public void setLineType(String lineType) {
        this.lineType = lineType;
    }

    public BigDecimal getLineBalance() {
        return lineBalance;
    }

    public void setLineBalance(BigDecimal lineBalance) {
        this.lineBalance = lineBalance;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getClosedDate() {
        return closedDate;
    }

    public void setClosedDate(Date closedDate) {
        this.closedDate = closedDate;
    }

}
