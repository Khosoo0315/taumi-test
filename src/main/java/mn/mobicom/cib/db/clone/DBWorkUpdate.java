/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mn.mobicom.cib.db.clone;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import mn.mobicom.cib.supply.dto.ErrorsDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class DBWorkUpdate {

    static private final Logger logger = LogManager.getLogger();

    public static void updateDBReceivablePayment(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String whereQuery = " WHERE c_id = '" + customerData.id + "'";

        try {
            conn = DB.getInstance().getConnection();
            String insertQuery = null;
            String errCode = null;
            if (errorDto != null) {
                errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
            }

            if (status) {
                insertQuery = "UPDATE T_CIB_RECEIVABLE_APP SET c_error = 'OK',"
                        + "c_app_status = '2',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = NULL,"
                        + "c_error_desc = NULL"
                        + whereQuery;
            } else {
                insertQuery = "UPDATE T_CIB_RECEIVABLE_APP SET c_error = 'NOK',"
                        + "c_app_status = '3',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = N'" + errCode + "',"
                        + "c_error_desc = N'" + errorDto.get(0).message + "'"
                        + whereQuery;
            }
            pstmt = conn.prepareStatement(insertQuery);
            int rowCount = pstmt.executeUpdate();
            logger.info("Inserted ReceivablePerformance " + rowCount + " with this datetoPay");
        } catch (SQLException e) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", e);
        } catch (Exception ex) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", ex);
        } finally {
            DB.getInstance().close(pstmt, conn);
        }
    }

    public static void updateDBReceivableNew(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String whereQuery = " WHERE c_id = '" + customerData.id + "'";

        try {
            conn = DB.getInstance().getConnection();
            String insertQuery = null;
            String errCode = null;
            if (errorDto != null) {
                errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
            }

            if (status) {
                insertQuery = "UPDATE T_CIB_RECEIVABLE_APP SET c_error = 'OK',"
                        + "c_app_status = '2',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = NULL,"
                        + "c_error_desc = NULL"
                        + whereQuery;
            } else {
                insertQuery = "UPDATE T_CIB_RECEIVABLE_APP SET c_error = 'NOK',"
                        + "c_app_status = '3',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = N'" + errCode + "',"
                        + "c_error_desc = N'" + errorDto.get(0).message + "'"
                        + whereQuery;
            }
            pstmt = conn.prepareStatement(insertQuery);
            int rowCount = pstmt.executeUpdate();
            logger.info("Inserted ReceivablePerformance " + rowCount + " with this datetoPay");
        } catch (SQLException e) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", e);
        } catch (Exception ex) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", ex);
        } finally {
            DB.getInstance().close(pstmt, conn);
        }
    }

    public static void updateDBReceivableClassChange(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String whereQuery = " WHERE c_id = '" + customerData.id + "'";

        try {
            conn = DB.getInstance().getConnection();
            String insertQuery = null;
            String errCode = null;
            if (errorDto != null) {
                errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
            }

            if (status) {
                insertQuery = "UPDATE T_CIB_RECEIVABLE_APP SET c_error = 'OK',"
                        + "c_app_status = '2',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = NULL,"
                        + "c_error_desc = NULL"
                        + whereQuery;
            } else {
                insertQuery = "UPDATE T_CIB_RECEIVABLE_APP SET c_error = 'NOK',"
                        + "c_app_status = '3',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = N'" + errCode + "',"
                        + "c_error_desc = N'" + errorDto.get(0).message + "'"
                        + whereQuery;
            }
            pstmt = conn.prepareStatement(insertQuery);
            int rowCount = pstmt.executeUpdate();
            logger.info("Inserted ReceivablePerformance " + rowCount + " with this datetoPay");
        } catch (SQLException e) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", e);
        } catch (Exception ex) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", ex);
        } finally {
            DB.getInstance().close(pstmt, conn);
        }
    }

    public static void updateDBLeasingClassChange(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String whereQuery = " WHERE c_id = '" + customerData.id + "'";

        try {
            conn = DB.getInstance().getConnection();
            String insertQuery = null;
            String errCode = null;
            if (errorDto != null) {
                errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
            }

            if (status) {
                insertQuery = "UPDATE T_CIB_LEASING_APP SET c_error = 'OK',"
                        + "c_app_status = '2',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = NULL,"
                        + "c_error_desc = NULL"
                        + whereQuery;
            } else {
                insertQuery = "UPDATE T_CIB_LEASING_APP SET c_error = 'NOK',"
                        + "c_app_status = '3',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = N'" + errCode + "',"
                        + "c_error_desc = N'" + errorDto.get(0).message + "'"
                        + whereQuery;
            }
            logger.debug("insertQuery : " + insertQuery);
            pstmt = conn.prepareStatement(insertQuery);
            int rowCount = pstmt.executeUpdate();
            logger.info("Inserted ReceivablePerformance " + rowCount + " with this datetoPay");
        } catch (SQLException e) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", e);
        } catch (Exception ex) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", ex);
        } finally {
            DB.getInstance().close(pstmt, conn);
        }
    }

    public static void updateDBLeasingNew(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String whereQuery = " WHERE c_id = '" + customerData.id + "'";

        try {
            conn = DB.getInstance().getConnection();
            String insertQuery = null;
            String errCode = null;
            if (errorDto != null) {
                errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
            }

            if (status) {
                insertQuery = "UPDATE T_CIB_LEASING_APP SET c_error = 'OK',"
                        + "c_app_status = '2',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = NULL,"
                        + "c_error_desc = NULL"
                        + whereQuery;
            } else {
                insertQuery = "UPDATE T_CIB_LEASING_APP SET c_error = 'NOK',"
                        + "c_app_status = '3',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = N'" + errCode + "',"
                        + "c_error_desc = N'" + errorDto.get(0).message + "'"
                        + whereQuery;
            }
            logger.debug("insertQuery : " + insertQuery);
            pstmt = conn.prepareStatement(insertQuery);
            int rowCount = pstmt.executeUpdate();
            logger.info("Inserted ReceivablePerformance " + rowCount + " with this datetoPay");
        } catch (SQLException e) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", e);
        } catch (Exception ex) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", ex);
        } finally {
            DB.getInstance().close(pstmt, conn);
        }
    }

    public static void updateDBLeasingPayment(CustomerData customerData, boolean status, String loanCode, List<ErrorsDto> errorDto) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        SimpleDateFormat simpleDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String whereQuery = " WHERE c_id = '" + customerData.id + "'";

        try {
            conn = DB.getInstance().getConnection();
            String insertQuery = null;
            String errCode = null;
            if (errorDto != null) {
                errCode = errorDto.get(0).code.length() >= 20 ? errorDto.get(0).code.substring(0, 19) : errorDto.get(0).code;
            }

            if (status) {
                insertQuery = "UPDATE T_CIB_LEASING_APP SET c_error = 'OK',"
                        + "c_app_status = '2',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = NULL,"
                        + "c_error_desc = NULL"
                        + whereQuery;
            } else {
                insertQuery = "UPDATE T_CIB_LEASING_APP SET c_error = 'NOK',"
                        + "c_app_status = '3',"
                        + "c_sent_date = '" + simpleDate.format(new Date()) + "',"
                        + "c_loan_code = N'" + loanCode + "',"
                        + "c_error_code = N'" + errCode + "',"
                        + "c_error_desc = N'" + errorDto.get(0).message + "'"
                        + whereQuery;
            }
            logger.debug("insertQuery : " + insertQuery);
            pstmt = conn.prepareStatement(insertQuery);
            int rowCount = pstmt.executeUpdate();
            logger.info("Inserted ReceivablePerformance " + rowCount + " with this datetoPay");
        } catch (SQLException e) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", e);
        } catch (Exception ex) {
            logger.error("Error from Helper.InsertCustomerDetialReceivable", ex);
        } finally {
            DB.getInstance().close(pstmt, conn);
        }
    }

}
