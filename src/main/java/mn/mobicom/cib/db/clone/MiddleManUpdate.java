/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.db.clone;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.client.MiddleManClient;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import mn.mobicom.cib.middleman.dto.LeasingCustomerUpdateReq;
import mn.mobicom.cib.middleman.dto.LeasingCustomerUpdateRes;
import mn.mobicom.cib.middleman.dto.ReceivableUpdateReq;
import mn.mobicom.cib.middleman.dto.ReceivableUpdateRes;
import mn.mobicom.cib.supply.dto.ErrorsDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class MiddleManUpdate {

    @EJB
    private MiddleManClient middleManClient;

    static private final Logger logger = LogManager.getLogger(MiddleMan.class);

    public LeasingCustomerUpdateRes updateDBLeasing(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        LeasingCustomerUpdateRes res = null;
        String errCode = null;
        if (errorDto != null) {
            errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
        }
        LeasingCustomerUpdateReq req = new LeasingCustomerUpdateReq();
        req.setId(Integer.parseInt(customerData.id));
        req.setSentDate(simpleDate.format(new Date()));
        req.setLoanCode(loanCode);
        if (status) {
            req.setError("OK");
            req.setAppStatus("2");
        } else {
            req.setError("NOK");
            req.setAppStatus("3");
            req.setErrorCode(errCode);
            if (errorDto != null) {
                req.setErrorDesc(errorDto.get(0).message);
            }
        }
        try {
            res = middleManClient.leasingCustomerUpdate(req);
        } catch (Exception e) {
            logger.error("middleman error {}", e.getMessage());
        }
        return res;
    }

    public ReceivableUpdateRes updateDBReceivable(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        ReceivableUpdateRes res = null;
        String errCode = null;
        if (errorDto != null) {
            errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
        }
        ReceivableUpdateReq req = new ReceivableUpdateReq();
        req.setId(Integer.parseInt(customerData.id));
        req.setSentDate(simpleDate.format(new Date()));
        req.setLoanCode(loanCode);
        if (status) {
            req.setError("OK");
            req.setAppStatus("2");
        } else {
            req.setError("NOK");
            req.setAppStatus("3");
            req.setErrorCode(errCode);
            if (errorDto != null) {
                req.setErrorDesc(errorDto.get(0).message);
            }
        }
        try {
            res = middleManClient.receivableUpdate(req);
        } catch (Exception e) {
            logger.error("middleman error {}", e.getMessage());
        }
        return res;
    }
}
