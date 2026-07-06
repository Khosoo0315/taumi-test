/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import java.io.Serializable;
import java.util.List;
import mn.mobicom.cib.titan.dto.TitanInquiryRes.Inquiry;

/**
 *
 * @author mendbayar.ba
 */
public class CheckUserDataRes implements Serializable {

    private String regNo;
    private String loanProblem;
    private List<Inquiry> inquiry;

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getLoanProblem() {
        return loanProblem;
    }

    public void setLoanProblem(String loanProblem) {
        this.loanProblem = loanProblem;
    }

    public List<Inquiry> getInquiry() {
        return inquiry;
    }

    public void setInquiry(List<Inquiry> inquiry) {
        this.inquiry = inquiry;
    }

}
