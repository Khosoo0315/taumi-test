/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.supply.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 *
 * @author mendbayar.ba
 */
public class TxnReq {

    public String jrno;
    @JsonFormat(pattern = "yyyy-MM-dd")
    public Date paidDate;
    public Number paidAmount;
    public Number itemNo;
}
