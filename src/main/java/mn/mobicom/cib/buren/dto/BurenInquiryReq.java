/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.buren.dto;

/**
 *
 * @author mendbayar.ba
 */
public class BurenInquiryReq {

    private String keyword;
    private ReportPurpose reportPurpose;
    private ResultType resultType;
    private boolean foreigncitizen;

    public enum ReportPurpose {
        NEW_LOAN,
        LOAN_CHECK,
        CITIZEN_REQUEST,
        ORG_REQUEST,
        LOAN;
    }

    public enum ResultType {
        CATEGORIZED,
        MERGED;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ReportPurpose getReportPurpose() {
        return reportPurpose;
    }

    public void setReportPurpose(ReportPurpose reportPurpose) {
        this.reportPurpose = reportPurpose;
    }

    public ResultType getResultType() {
        return resultType;
    }

    public void setResultType(ResultType resultType) {
        this.resultType = resultType;
    }

    public boolean isForeigncitizen() {
        return foreigncitizen;
    }

    public void setForeigncitizen(boolean foreigncitizen) {
        this.foreigncitizen = foreigncitizen;
    }

}
