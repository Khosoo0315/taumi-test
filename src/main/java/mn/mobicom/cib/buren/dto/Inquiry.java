/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.buren.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 *
 * @author mendbayar.ba
 */
public class Inquiry {

    public Integer ROWNUM;
    public String AA_ORGCODE;
    public String AA_LOANCODE;
    public String LASTNAME;
    public String CUSTOMERNAME;
    public String REGISTERNO;
    public String LOANTYPE;
    public String CURRENCYCODE;
    public BigDecimal ADVAMOUNT;
    public String EXPDATE;
    public String STARTEDDATE;
    public String PAID_DATE;
    public BigDecimal INTERESTINPREC;
    public BigDecimal BALANCE;
    public String LOANCLASS;
    public List<String> SUBMRTNAME;
    public List<String> STATEREGISTERNO;
    public String ORGNAME;
    public String DESCRIPTION;
    public String COREGISTERNO;
    public String COLASTNAME;
    public String COFIRTNAME;
    public String COSTATEREGISTERNO;
    public String RELATION_TYPE;
    public List<SUBMRT> SUBMRT;

    public static class SUBMRT {

        public String NAME;
        public String NUMBER;

    }

}
