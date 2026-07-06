/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.buren.dto;

import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class BurenInquiryRes {

    public Customer customer;
    public Integer count;
    public String pdf;
    public List<String> liveStocks;
    public List<Inquiry> inquiry;
    public Integer status_code;
    public String message;

}
