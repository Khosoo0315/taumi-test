/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.service;

import java.math.BigDecimal;
import javax.ejb.Stateless;
import mn.mobicom.cib.dto.CheckUserDataRes;
import mn.mobicom.cib.exception.ApiException;
import mn.mobicom.cib.inquire.dto.Inquiry;
import mn.mobicom.cib.inquire.dto.InquiryRes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class NiceService {

    static private final Logger logger = LogManager.getLogger(CibService.class);
    
    public CheckUserDataRes loanDataNiceLogic(InquiryRes inquiryRes) throws ApiException {
        CheckUserDataRes res = new CheckUserDataRes();
        
        res.setRegNo(inquiryRes.getCustomer().getRegNo());
        if (inquiryRes.getInquiry().isEmpty() || inquiryRes.getInquiry() == null) {
            res.setLoanProblem("N");
            return res;
        }
        for (Inquiry inquiry : inquiryRes.getInquiry()) {
            if (inquiry.getBalance().compareTo(new BigDecimal(0)) > 0) {
                switch (inquiry.getLoanClass()) {
                    case "Анхаарал хандуулах":
                        res.setLoanProblem("Y");
                        return res;
                    case "Хэвийн бус":
                        res.setLoanProblem("Y");
                        return res;
                    case "Эргэлзээтэй":
                        res.setLoanProblem("Y");
                        return res;
                    case "Муу":
                        res.setLoanProblem("Y");
                        return res;
                    default:
                        res.setLoanProblem("N");
                        break;
                }
            } else {
                res.setLoanProblem("N");
            }
        }
        return res;
    }
}
