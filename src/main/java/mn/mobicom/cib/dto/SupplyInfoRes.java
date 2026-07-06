/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class SupplyInfoRes {

    public String responsecode;
    public String responsemsg;
    public String datapack_no;
    public boolean success;
    public List<Response> response;

    public static class Response {

        public String clientid;
        public List<Cust> cust;

        public static class Cust {

            public String reg_no;
            public String cust_code;
            public boolean success;
        }
        public List<Ln> ln;

        public static class Ln {

            public String account_no;
            public String loan_code;
            public boolean success;
        }
        public List<Nrs> nrs;

        public static class Nrs {

            public Number itemno;
            public boolean success;
        }
    }
}
