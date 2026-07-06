/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.ejb.Stateless;
import mn.mobicom.cib.dto.CheckUserDataRes;
import mn.mobicom.cib.inquire.dto.Inquiry;
import mn.mobicom.cib.inquire.dto.InquiryRes;
import mn.mobicom.cib.titan.dto.TitanInquiryRes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@Stateless
public class SmsService {

    public static Logger logger = LogManager.getLogger(SmsService.class);

    public CheckUserDataRes loanDataSmsLogic(InquiryRes inquiryRes) {
        CheckUserDataRes res = new CheckUserDataRes();
        res.setRegNo(inquiryRes.getCustomer().getRegNo());
        if (inquiryRes.getInquiry().isEmpty()) {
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

    public CheckUserDataRes smsRuleCheck(TitanInquiryRes inquiryRes) {
        CheckUserDataRes res = new CheckUserDataRes();
        res.setRegNo(inquiryRes.service.custregno);
        res.setInquiry(inquiryRes.inquiry);
        Integer expiredLoan = 0;
        boolean dateParseRes = false;
        if (inquiryRes.getInquiry().isEmpty()) {
            res.setLoanProblem("N");
            return res;
        }
        for (TitanInquiryRes.Inquiry inquiry : inquiryRes.getInquiry()) {
            if (inquiry.balance.compareTo(new BigDecimal(0)) == 0) {
                switch (inquiry.cls_name) {
                    case "Хэвийн":
                        res.setLoanProblem("N");
                        break;
                    case "Анхаарал хандуулах":
                        expiredLoan = expiredLoan + 1;
                        if (expiredLoan <= 2) {
                            res.setLoanProblem("N");
                        } else {
                            res.setLoanProblem("Y");
                            return res;
                        }
                        break;
                    case "Хэвийн бус":
                        dateParseRes = dateParse(inquiry.maturity_date);
                        if (dateParseRes) {
                            res.setLoanProblem("N");
                        } else {
                            res.setLoanProblem("Y");
                            return res;
                        }
                        break;
                    case "Эргэлзээтэй":
                        dateParseRes = dateParse(inquiry.maturity_date);
                        if (dateParseRes) {
                            res.setLoanProblem("N");

                        } else {
                            res.setLoanProblem("Y");
                            return res;
                        }
                        break;
                    case "Муу":
                        dateParseRes = dateParse(inquiry.maturity_date);
                        if (dateParseRes) {
                            res.setLoanProblem("N");
                        } else {
                            res.setLoanProblem("Y");
                            return res;
                        }
                        break;
                    default:
                        res.setLoanProblem("N");
                        break;
                }
            } else if (inquiry.balance.compareTo(new BigDecimal(0)) > 0) {
                switch (inquiry.cls_name) {
                    case "Хэвийн":
                        res.setLoanProblem("N");
                        break;
                    case "Анхаарал хандуулах":
                        expiredLoan = expiredLoan + 1;
                        if (expiredLoan > 2) {
                            res.setLoanProblem("Y");
                            return res;
                        }
                        break;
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
            }
        }
        return res;
    }

    public boolean dateParse(String closedDate) {
        boolean res = false;
        String[] closedDateArray = closedDate.split("-");
        int closedDateYear = Integer.parseInt(closedDateArray[0]);
        int closedDateMonth = Integer.parseInt(closedDateArray[1]);
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.MONTH, -24);
        Date d = c.getTime();
        String ruleDateString = format.format(d);
        String[] ruleDateSplitedArray = ruleDateString.split("-");
        int ruleDateYear = Integer.parseInt(ruleDateSplitedArray[0]);
        int ruleDateMonth = Integer.parseInt(ruleDateSplitedArray[1]);
        if (closedDateYear == ruleDateYear && closedDateMonth <= ruleDateMonth) {
            res = true;
        } else if (closedDateYear < ruleDateYear) {
            res = true;
        } else {
            res = false;
        }
        return res;
    }

}
