/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.dto;

import java.math.BigDecimal;

/**
 *
 * @author mendbayar.ba
 */
public class SupplyInfoMFReq {

    public String dataPackageNo;
    public Customer customer;

    public static class Customer {

        public String action;
        public String customerCode;
        public String description;
        public String bankCode;
        public String branchCode;
        public String isOrganization;
        public String customerName;
        public String customerLastName;
        public String isForeign;
        public String birthDate;
        public String address;
        public String registerNo;
    }
    public Loan loan;

    public static class Loan {

        public String action;
        public BigDecimal provideLoanSize;
        public BigDecimal balance;
        public String provenance;
        public String startedDate;
        public String expDate;
        public String currencyCode;
        public String sectorCode;
        public BigDecimal interestInPerc;
        public String commissionPerc;
        public String fee;
        public String classCode;
        public String inType;
        public Transactions transactions;

        public static class Transactions {

            public String chartType;
            public LoanDetails loanDetails;

            public static class LoanDetails {

                public String detailAction;
                public String detailDatetoPay;
                public BigDecimal detailAmounttoPay;
            }
            public String inerestChartType;
            public InterestDetails interestDetails;

            public static class InterestDetails {

                public String interestDetailAction;
                public String interestDetailDatetoPay;
                public String interestDetailAmounttoPay;
            }
        }

    }
}
