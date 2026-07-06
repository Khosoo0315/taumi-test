/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.supply.dto;

import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class SupplyRes {

    public String datapack_no;
    public boolean success;
    public List<ErrorsDto> errors;
    public List<Response> response;
    public String responsemsg;

    public static class Response {

        public String clientid;

        public List<Cust> cust;

        public static class Cust {

            public String reg_no;
            public String cust_code;
            public boolean success;
            public List<ErrorsDto> errors;
        }
        public List<Line> line;

        public static class Line {

            public String account_no;
            public String loan_code;
            public boolean success;
            public List<ErrorsDto> errors;
        }
        public List<Ls> ls;

        public static class Ls {

            public String account_no;
            public String loan_code;
            public boolean success;
            public List<ErrorsDto> errors;
        }
        public List<Rcv> rcv;

        public static class Rcv {

            public String account_no;
            public String loan_code;
            public boolean success;
            public List<ErrorsDto> errors;
        }
    }
}
