/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class SupplyInfoReq {

    public String datapack_no;

    public static class Data {

        public Cust cust;

        public static class Cust {

            public String legal_status;
            public String inst_id;
            public String cust_name;
            public String cust_lname;
            public String birth_date;
            public String state_regno;
            public String reg_no;
            public String mobileno;
            public String email;
            public String dir_lname;
            public String dir_name;
            public String dir_regno;
            public Number dir_citizen;
            public String addr1;
            public Number is_foreign;
            public String org_type;
            public String shareholder_count;
            public String emp_count;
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
        public Ln ln;

        public static class Ln {

            public String lntype;
            public String account_no;
            public String branch_no;
            public Number adv_amount;
            public Number princ_bal;
            public String provenance;
            public String adv_date;
            public Date maturity_date;
            public String purp_code;
            public String curr_code;
            public Number int_rate;
            public Number fee_rate;
            public Number fee_amount;
            public String cls_code;
            public String repay_method;
            public String description;
            public Number status;
            public String payment_type;
        }
        public List<Nrs> nrs;

        public static class Nrs {

            public BigDecimal pay_amount;
            public String pay_date;
            public String pay_method;
            public String payment_type;
            public Number branchno;
            public String nrstype;
            public Number itemno;
        }

    }
}
