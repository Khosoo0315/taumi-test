/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.supply.dto;

import java.util.Date;
import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class Cust {

    public String legal_status;
    public String inst_id;
    public String branch_no;
    public String cust_name;
    public String cust_lname;
    public String birth_date;
    public String reg_no;
    public String dir_lname;
    public String dir_name;
    public String dir_regno;
    public Number dir_citizen;
    public String addr1;
    public Number is_foreign;
    public String cust_code;
    public Number cust_type;
    public List<Opers> opers;

    public static enum Opers {
        A02,
        C21,
        J60,
        K66
    }
}
