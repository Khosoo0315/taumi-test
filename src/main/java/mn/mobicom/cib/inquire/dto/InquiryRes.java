/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.inquire.dto;

import java.util.List;
import mn.mobicom.cib.buren.dto.BurenInquiryRes;
import mn.mobicom.cib.titan.dto.TitanInquiryRes;

/**
 *
 * @author mendbayar.ba
 */
public class InquiryRes {

    private Customer customer;
    private List<Inquiry> inquiry;
    private String responsecode;
    private String responsemsg;
    private TitanInquiryRes titanResponse;
    private BurenInquiryRes burenResponse;

    public String getResponsecode() {
        return responsecode;
    }

    public void setResponsecode(String responsecode) {
        this.responsecode = responsecode;
    }

    public String getResponsemsg() {
        return responsemsg;
    }

    public void setResponsemsg(String responsemsg) {
        this.responsemsg = responsemsg;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<Inquiry> getInquiry() {
        return inquiry;
    }

    public void setInquiry(List<Inquiry> inquiry) {
        this.inquiry = inquiry;
    }

    public TitanInquiryRes getTitanResponse() {
        return titanResponse;
    }

    public void setTitanResponse(TitanInquiryRes titanResponse) {
        this.titanResponse = titanResponse;
    }

    public BurenInquiryRes getBurenResponse() {
        return burenResponse;
    }

    public void setBurenResponse(BurenInquiryRes burenResponse) {
        this.burenResponse = burenResponse;
    }

}
