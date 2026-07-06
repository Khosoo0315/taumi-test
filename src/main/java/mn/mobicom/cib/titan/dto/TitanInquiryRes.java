/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.titan.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class TitanInquiryRes {

    //Хариуны код
    public String responsecode;
    //Хариуны тайлбар
    public String responsemsg;

    public Service service;

    public static class Service {

        public String clientid;
        public String productno;
        public String purptypeid;
        public String acnttypeid;
        public String custtypeid;
        public String custregno;
        public String custemail;
        public Integer custphone;
        public Integer statusid;
        public String responsecode;
        public String responsemsg;
        public String created_at;
        public Integer created_by;
        public String purposedesc;
        public BigDecimal id;
        public String servicecode;
        public Integer servicedetailcount;
        public String servicedetaildate;
        public BigDecimal price;
        public String fromaccountno;
        public String toaccountno;
        public String txndatetime;
        public Number is_paid;
        public BigDecimal jrno;
        public String txnrescode;
        public PurpType purp_type;

        public static class PurpType {

            public Integer id;
            public Integer parentid;
            public String value;
            public String name;
            public String info;
            public String maintype;
            public String haschild;
            public Integer status;
        }
    }
    public Cust cust;

    public static class Cust {

        public Number custid;
        public String cust_name;
        public String cust_lname;
        public Integer cust_type;
        public String custregno;
        public String cust_state_regno;
        public String cust_dir_name;
        public String cust_dir_lname;
        public String cust_work;
        public String cust_address;
    }
    public Product product;

    public static class Product {

        public String productno;
        public String productname;
        public String inquiry_typeid;
        public String inquiry_typename;
    }
    public User user;

    public static class User {

        public String firstname;
        public String lastname;
        public Client client;

        public static class Client {

            public String clientname;
            public String clientlname;
            public String clienttypeid;
            public String address;
            public String phone;
            public String email;
            public String registerno;
        }
        public Branch branch;

        public static class Branch {

            public String branchno;
            public String branchname;
        }
    }
    public Own own;

    public static class Own {

        public String clientname;
        public String clientlname;
        public String clienttypeid;
        public String address;
        public String phone;
        public String email;
        public String registerno;
    }
    public List<Inquiry> inquiry;

    public static class Inquiry {

        public String dutytype;
        public String dutytypename;
        public Integer clientid;
        public String clientname;
        public String clientlastname;
        public Number custid;
        public String adv_date;
        public String maturity_date;
        public String maturity_date2;
        public BigDecimal adv_amount;
        public BigDecimal balance;
        public String curr_code;
        public String cls_code;
        public String cls_name;
        public String purp_code;
        public String purp_name;
        public Integer int_rate;
        public String closed_date;
        public List<Colls> colls;

        public static class Colls {

            public String coll_regno;
            public String state_regno;
            public String sub_coll_type;
        }
    }
    public Tax tax;

    public static class Tax {

        public Integer id;
        public String providerid;
        public String jrno;
        public String clientid;
        public String customerno;
        public BigDecimal amount;
        public BigDecimal vat;
        public BigDecimal cashamount;
        public BigDecimal noncashamount;
        public Integer billtype;
        public String taxtype;
        public String res_billid;
        public String res_qrdata;
        public String res_internalcode;
        public String res_date;
        public String res_lottery;
        public String res_lotterywarningmsg;
        public String res_success;
        public String res_errorcode;
        public String res_message;
        public String created_at;
        public String res_warningmsg;
        public String prev_id;
    }
    public List<RelInquiry> relInquiry;

    public static class RelInquiry {

        public Cust cust;

        public static class Cust {

            public String custid;
            public String cust_name;
            public String cust_lname;
            public String regno;
            public Integer cust_type;
            public String reltype;
            public String reltypename;

        }
        public String dutytype;
        public String dutytypename;
        public Integer clientid;
        public String clientname;
        public String clientlastname;
        public Number custid;
        public String adv_date;
        public String maturity_date;
        public String maturity_date2;
        public BigDecimal adv_amount;
        public BigDecimal balance;
        public String curr_code;
        public String cls_code;
        public String cls_name;
        public String purp_code;
        public String purp_name;
        public Integer int_rate;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public Cust getCust() {
        return cust;
    }

    public void setCust(Cust cust) {
        this.cust = cust;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Own getOwn() {
        return own;
    }

    public void setOwn(Own own) {
        this.own = own;
    }

    public List<Inquiry> getInquiry() {
        return inquiry;
    }

    public void setInquiry(List<Inquiry> inquiry) {
        this.inquiry = inquiry;
    }

    public Tax getTax() {
        return tax;
    }

    public void setTax(Tax tax) {
        this.tax = tax;
    }

    public List<RelInquiry> getRelInquiry() {
        return relInquiry;
    }

    public void setRelInquiry(List<RelInquiry> relInquiry) {
        this.relInquiry = relInquiry;
    }

}
