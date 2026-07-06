package mn.mobicom.cib.db.clone;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import mn.mobicom.cib.db.clone.dto.CustomerData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 *
 * @author mendbayar.ba
 */
@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
public class DBWork {

    static private final Logger logger = LogManager.getLogger(DBWork.class);
    static private final String NEW_USER_INFO_LEASING_QUERY1 = " SELECT '01' + c_register CUSTOMER_CD,\n"
            + " c_id ID,\n"
            + "  c_cib_id LOAN_DESC,\n"
            + "  '00015mcc00' BANK_CD,\n"
            + "  '00015mcc01' BRANCH_CD,\n"
            + "  1 IS_ORG,\n"
            + "  ccfname FIRST_NM,\n"
            + "  cclname LAST_NM,\n"
            + "  1 IS_FOREIGN,\n"
            + "  c_birthday BIRTHDAY,\n"
            + "  T1.c_insert_date UPDATE_DATE,\n"
            + "  CASE\n"
            + "  WHEN (ISNULL(cccity,'') + ' ' + ISNULL(ccstate,'') + ' ' + ISNULL(ccstreet,'') + ' ' + ISNULL(ccaddr2,'') + ' ' + ISNULL(ccstreetno,'')) IS NULL OR\n"
            + "  (ISNULL(cccity,'') + ' ' + ISNULL(ccstate,'') + ' ' + ISNULL(ccstreet,'') + ' ' + ISNULL(ccaddr2,'') + ' ' + ISNULL(ccstreetno,'')) LIKE '    ' THEN N'Монгол улс'\n"
            + "  ELSE ISNULL(cccity,'') + ' ' + ISNULL(ccstate,'') + ' ' + ISNULL(ccstreet,'') + ' ' + ISNULL(ccaddr2,'') + ' ' + ISNULL(ccstreetno,'') END ADDRESS,\n"
            + "  c_register REG_NO,\n"
            + "  'S96' SECTOR_CODE,\n"
            + "  NULL JOB,\n"
            + "  NULL      COMP_TYPE_CD,\n"
            + "  NULL      COMP_CEO_FNM,\n"
            + "  NULL      COMP_CEO_LNM,\n"
            + "  0 COMP_CEO_IS_FOREIGN,\n"
            + "  c_register COMP_CEO_REG,\n"
            + "  c_cib_actual_balance ADV_AMOUNT,\n"
            + "  c_cib_actual_balance BALANCE,\n"
            + "  c_cib_leasing_start   LEA_START_DATE,\n"
            + "  c_expiry_date EXP_DATE,\n"
            + "  'MNT'     CURR_TYPECODE,\n"
            + "  'J63' SECTOR_CD,\n"
            + "  '0' INTEREST_PER,\n"
            + "  '0' COMMISSION_PER,\n"
            + "  '0' FEE,\n"
            + "    c_expiry_date MOD_EXP_DATE,\n"
            + "  c_loan_class    CLASS_CD,\n"
            + "  '1' APPROVED,\n"
            + "  '04'      TRAN_CHAR_TYPE,\n"
            + "  '04'      TRAN_INTREST_CHAR_TYPE\n"
            + "   FROM T_CIB_LEASING_APP T1,\n"
            + "   BSCS.dbo.customer_all cu (nolock),\n"
            + "   BSCS.dbo.ccontact_all ca (nolock)\n"
            + "  WHERE t1.c_custnum = cu.custnum\n"
            + "  and cu.customer_id = ca.customer_id\n"
            + "  and ca.ccbill = 'X'\n"
            + "  and c_status IN (7)\n"
            + "  and c_app_status = 0\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    static private final String NEW_USER_INFO_LEASING_QUERY3 = "SELECT '01' + c_register CUSTOMER_CD,\n"
            + "t2.c_cib_leasing_start LEA_START_DATE,\n"
            + "c_bill_date DATE_TOPAY,\n"
            + "c_fees_amount*1.1  AMOUNT_TOPAY ,\n"
            + "'0'  INTEREST_PAY\n"
            + "FROM T_CIB_LEASING_APP T1,T_CIB_LEASING_GRAPH T2\n"
            + "WHERE T1.C_OCC_SEQ = T2.C_OCC_SEQ\n"
            + "AND t1.CO_ID = T2.c_COID\n"
            + "AND T1.C_STATUS = 7\n"
            + "AND C_APP_STATUS = 0\n"
            + "order by 1,3";
    static private final String NEW_USER_INFORMATION_RECEIVABLE = " SELECT\n"
            + " c_id ID,\n"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_cib_actual_curbalance BALANCE,\n"
            + "	c_cib_actual_curbalance ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	'01' LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	c_exp_date DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	c_cib_actual_curbalance AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + " CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	[T_CIB_RECEIVABLE_APP] T1\n"
            + "	LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "	LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND C_PAYMENT_NOTE IN (1)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n "
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    static private final String PAYMENT_LEASING = "  SELECT\n"
            + " c_id ID,\n"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_cib_id LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_cib_actual_balance ADV_AMOUNT,\n"
            + "	C_CIB_CURRENT - (\n"
            + "		C_OCC_PERIOD * C_LEASING_MONTHLY\n"
            + "	) BALANCE,\n"
            + "	c_cib_leasing_start LEA_START_DATE,\n"
            + "	c_expiry_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'J63' SECTOR_CD,\n"
            + "	'0' INTEREST_PER,\n"
            + "	'0' COMMISSION_PER,\n"
            + "	'0' FEE,\n"
            + "	c_expiry_date MOD_EXP_DATE,\n"
            + "	c_loan_class CLASS_CD,\n"
            + "	'1' APPROVED,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_insert_date UPDATE_DATE,\n"
            + "	(\n"
            + "		C_OCC_PERIOD * C_LEASING_MONTHLY\n"
            + "	) AMOUNTTOPAY,\n"
            + "	0 INTEREST_PAY,\n"
            + " CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CODE,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	T_CIB_LEASING_APP T1\n"
            + "	LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "	LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND c_status IN (1)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    static private final String PAYMENT_LEASING_TERMINATION = "SELECT\n"
            + " c_id ID,\n"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_cib_id LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_cib_actual_balance ADV_AMOUNT,\n"
            + "	0 BALANCE,\n"
            + "	c_cib_leasing_start LEA_START_DATE,\n"
            + "	c_expiry_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'J63' SECTOR_CD,\n"
            + "	'0' INTEREST_PER,\n"
            + "	'0' COMMISSION_PER,\n"
            + "	'0' FEE,\n"
            + "	c_expiry_date MOD_EXP_DATE,\n"
            + "	c_loan_class CLASS_CD,\n"
            + "	'1' APPROVED,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	c_cib_leasing_start LEA_START_DATE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_insert_date UPDATE_DATE,\n"
            + "	c_cib_current AMOUNTTOPAY,\n"
            + "	0 INTEREST_PAY,\n"
            + "	CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CODE,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	T_CIB_LEASING_APP T1\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND c_status IN (3,6)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    private static final String LEASING_CLASS_CHANGE = "SELECT\n"
            + " c_id ID,\n"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_cib_id LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_cib_actual_balance ADV_AMOUNT,\n"
            + "	C_CIB_CURRENT BALANCE,\n"
            + "	c_cib_leasing_start LEA_START_DATE,\n"
            + "	c_expiry_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECD,\n"
            + "	'J63' SECTOR_CD,\n"
            + "	'0' INTEREST_PER,\n"
            + "	'0' COMMISSION_PER,\n"
            + "	'0' FEE,\n"
            + "	c_expiry_date MOD_EXP_DATE,\n"
            + "	c_loan_class CLASS_CD,\n"
            + "	'1' APPROVED,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_insert_date UPDATE_DATE,\n"
            + "	0 AMOUNT_TOPAY,\n"
            + "	0 INTEREST_PAY,\n"
            + "	CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + "	'S96' SECTOR_CODE,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " NULL COMP_CEO_IS_FOREIGN,\n"
            + " NULL COMP_CEO_REG\n"
            + "FROM\n"
            + "	T_CIB_LEASING_APP T1\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND c_status IN (8)\n"
            + "AND c_app_status = 0\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    static private final String PAYMENT_RECEIVABLE = "  SELECT\n"
            + " c_id ID,"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	0 BALANCE,\n"
            + "	c_cib_actual_curbalance ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	'01' LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	C_CIB_CURBALANCE AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + " CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " NULL COMP_CEO_IS_FOREIGN,\n"
            + " NULL COMP_CEO_REG\n"
            + "FROM\n"
            + "	[T_CIB_RECEIVABLE_APP] T1\n"
            + "	LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "	LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND C_PAYMENT_NOTE IN (2)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    private static final String PARTIAL_PAYMENT_RECEIVABLE = "SELECT\n"
            + " c_id ID,"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_billing_curbalance BALANCE,\n"
            + "	c_cib_actual_curbalance ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	c_loan_class LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	c_payment AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + "	CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	[T_CIB_RECEIVABLE_APP] T1\n"
            + "\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND C_PAYMENT_NOTE IN (4)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    private static final String BADDEPT_PAYMENT_RECEIVABLE = "SELECT\n"
            + " c_id ID,"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	0 BALANCE,\n"
            + "	c_cib_actual_curbalance ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	'01' LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	C_CIB_CURBALANCE AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + "	CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "T_CIB_RECEIVABLE_APP T1\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND C_PAYMENT_NOTE IN (9)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    public static final String PAYMENT_RECEIVABLE_SEVEN = "SELECT DISTINCT\n"
            + " c_id ID,"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	0 BALANCE,\n"
            + "	c_cib_actual_curbalance ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	'01' LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	C_CIB_CURBALANCE AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + "	CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	[T_CIB_RECEIVABLE_APP] T1\n"
            + "\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND C_PAYMENT_NOTE IN (7)\n"
            + "AND c_app_status = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    public static final String PARTIAL_PAYMENT_RECEIVABLE_EIGHT = "SELECT\n"
            + " c_id ID,"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_cib_curbalance - c_payment BALANCE,\n"
            + "	c_cib_actual_curbalance  ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	c_loan_class LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	c_payment AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + "	CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	[T_CIB_RECEIVABLE_APP] T1\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	t1.c_custnum = cu.custnum\n"
            + "AND cu.customer_id = ca.customer_id\n"
            + "AND ca.ccbill = 'X'\n"
            + "AND C_PAYMENT_NOTE IN (8)\n"
            + "AND C_APP_STATUS = 0\n"
            + "AND (c_custnum = ? or ? IS NULL)\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";
    static private final String RECEIVABLE_CLASS_CHANGE = "SELECT\n"
            + " c_id ID,"
            + "	'01' + c_register CUSTOMER_CD,\n"
            + "	c_custnum LOAN_DESC,\n"
            + "	'00015mcc00' BANK_CD,\n"
            + "	'00015mcc01' BRANCH_CD,\n"
            + "	1 IS_ORG,\n"
            + "	ccfname FIRST_NM,\n"
            + "	cclname LAST_NM,\n"
            + "	1 IS_FOREIGN,\n"
            + "	c_birthday BIRTHDAY,\n"
            + "	c_cib_curbalance - c_payment BALANCE,\n"
            + "	c_cib_actual_curbalance ADV_AMOUNT,\n"
            + "	c_cib_insertdate REC_START_DATE,\n"
            + "	c_exp_date EXP_DATE,\n"
            + "	'MNT' CURR_TYPECODE,\n"
            + "	'01' TYPE,\n"
            + "	c_loan_class LOAN_CLASSCODE,\n"
            + "	'1' APPROVED,\n"
            + "	c_exp_date MOD_EXP_DATE,\n"
            + "	'04' TRAN_CHAR_TYPE,\n"
            + "	'04' TRAN_INTREST_CHAR_TYPE,\n"
            + "	CAST (GETDATE() AS DATE) DATE_TOPAY,\n"
            + " T1.c_updated_date UPDATE_DATE,\n"
            + "	c_payment AMOUNTTOPAY,\n"
            + "	0 REC_INTEREST,\n"
            + " CASE\n"
            + "WHEN (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") IS NULL\n"
            + "OR (\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + ") LIKE '    ' THEN\n"
            + "	N'Монгол улс'\n"
            + "ELSE\n"
            + "	ISNULL(cccity, '') + ' ' + ISNULL(ccstate, '') + ' ' + ISNULL(ccstreet, '') + ' ' + ISNULL(ccaddr2, '') + ' ' + ISNULL(ccstreetno, '')\n"
            + "END ADDRESS,\n"
            + " c_register REG_NO,\n"
            + " 'S96' SECTOR_CD,\n"
            + " NULL JOB,\n"
            + " NULL COMP_TYPE_CD,\n"
            + " NULL COMP_CEO_FNM,\n"
            + " NULL COMP_CEO_LNM,\n"
            + " 0 COMP_CEO_IS_FOREIGN,\n"
            + " c_register COMP_CEO_REG\n"
            + "FROM\n"
            + "	[T_CIB_RECEIVABLE_APP] T1\n"
            + "LEFT OUTER JOIN BSCS.dbo.customer_all cu (nolock) ON t1.c_custnum = cu.custnum\n"
            + "LEFT OUTER JOIN BSCS.dbo.ccontact_all ca (nolock) ON cu.customer_id = ca.customer_id\n"
            + "WHERE\n"
            + "	ca.ccbill = 'X'\n"
            + "AND c_payment_note = 10\n"
            + "AND C_APP_STATUS = 0\n"
            + "  ORDER BY c_id\n"
            + "  OFFSET #offset rows\n"
            + "  fetch next #fetch rows only ";

    public static List<CustomerData> newUserInfoLeasing(String offset, String dbPageLimit) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();

        logger.debug("getting user list: newUserInformationLeasingSheet1");
        String selectQuery = NEW_USER_INFO_LEASING_QUERY1.replaceAll("#offset", offset)
                .replaceAll("#fetch", dbPageLimit);
        try {
            connection = DB.getInstance().getConnection();

            ps = connection.prepareStatement(selectQuery);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(newUserInfoLeasing(rs));
            }
            return list;
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
    }

    public static List<CustomerData> newUserInformationReceivable(String offset, String dbPageLimit) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<CustomerData>();
        logger.info("getting user list: newUserInformationReceivable");
        String selectQuery = NEW_USER_INFORMATION_RECEIVABLE.replaceAll("#offset", offset)
                .replaceAll("#fetch", dbPageLimit);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);

            rs = ps.executeQuery();
            while (rs.next()) {
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }
            return list;
        } catch (SQLException ex) {
            logger.error("", ex);
            throw ex;
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
    }

    public static List<CustomerData> receivablePayment(String offset, String dbPageLimit) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: receivablePayment");
        String selectQuery = PAYMENT_RECEIVABLE.replaceAll("#offset", offset)
                .replaceAll("#fetch", dbPageLimit);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();

            while (rs.next()) {
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }

        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
        return list;
    }

    public static List<CustomerData> partialReceivablePayment(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: partialReceivablePayment");
        String selectQuery = PARTIAL_PAYMENT_RECEIVABLE.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);

            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();

            while (rs.next()) {
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
        return list;
    }

    public static List<CustomerData> baddeptReceivablePayment(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: baddeptReceivablePayment");
        String selectQuery = BADDEPT_PAYMENT_RECEIVABLE.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();
            while (rs.next()) {
                logger.debug("cus cd : " + rs.getString("CUSTOMER_CD"));
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
        return list;
    }

    public static List<CustomerData> receivablePaymentSeven(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: ReceivablePaymentSeven");
        String selectQuery = PAYMENT_RECEIVABLE_SEVEN.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();

            while (rs.next()) {
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
        return list;
    }

    public static List<CustomerData> partialReceivablePaymentEight(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: partialReceivablePaymentEight");
        String selectQuery = PARTIAL_PAYMENT_RECEIVABLE_EIGHT.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();

            while (rs.next()) {
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
        return list;
    }

    public static List<CustomerData> receivableClassChange(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: receivableClassChange");
        String selectQuery = RECEIVABLE_CLASS_CHANGE.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            rs = ps.executeQuery();

            while (rs.next()) {
                CustomerData cd = receivableData(rs);
                list.add(cd);
            }
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
        return list;
    }

    public static List<CustomerData> leasingClassChange(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: leasingClassChange");
        String selectQuery = LEASING_CLASS_CHANGE.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            rs = ps.executeQuery();

            while (rs.next()) {
                CustomerData cd = leasingClassChangeData(rs);
                list.add(cd);
            }
            return list;
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
    }

    public static List<CustomerData> paymentLeasing(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<CustomerData>();
        logger.info("getting user list: paymentLeasing");
        String selectQuery = PAYMENT_LEASING.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();
            while (rs.next()) {
                CustomerData cd = paymentLeasingData(rs);
                list.add(cd);
            }
            return list;
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
    }

    public static List<CustomerData> paymentLeasingTermination(String offset, String fetch) throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<CustomerData>();
        logger.info("getting user list: paymentLeasing");
        String selectQuery = PAYMENT_LEASING_TERMINATION.replaceAll("#offset", offset)
                .replaceAll("#fetch", fetch);
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(selectQuery);
            ps.setString(1, null);
            ps.setString(2, null);
            rs = ps.executeQuery();
            while (rs.next()) {
                CustomerData cd = paymentLeasingDataTermination(rs);
                list.add(cd);
            }
            return list;
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }
    }

    private static CustomerData newUserInfoLeasing(ResultSet rs) throws SQLException {
        CustomerData cd = new CustomerData();
        cd.id = rs.getString("ID");
        cd.customerCode = rs.getString("CUSTOMER_CD");
        cd.loanDesc = rs.getString("LOAN_DESC");
        cd.bankNo = rs.getString("BANK_CD");
        cd.branchCode = rs.getString("BRANCH_CD");
        cd.isOrg = rs.getString("IS_ORG");
        cd.firstName = rs.getString("FIRST_NM");
        cd.lastName = rs.getString("LAST_NM");
        cd.isForeign = rs.getString("IS_FOREIGN");
        cd.birthday = rs.getString("BIRTHDAY");
        cd.address = rs.getString("ADDRESS");
        cd.regNo = rs.getString("REG_NO");
        cd.updateDate = rs.getString("UPDATE_DATE");
        cd.sectorCode = rs.getString("SECTOR_CODE");
        cd.job = rs.getString("JOB");
        cd.compTypeCode = rs.getString("COMP_TYPE_CD");
        cd.compCeoFnm = rs.getString("COMP_CEO_FNM");
        cd.compCeoLnm = rs.getString("COMP_CEO_LNM");
        cd.compCeoIsForeign = rs.getString("COMP_CEO_IS_FOREIGN");
        cd.compCeReg = rs.getString("COMP_CEO_REG");
        cd.advAmount = rs.getBigDecimal("ADV_AMOUNT");
        cd.balance = rs.getBigDecimal("BALANCE");
        cd.startDate = rs.getDate("LEA_START_DATE");
        cd.expDate = rs.getDate("EXP_DATE");
        cd.currTypeCode = rs.getString("CURR_TYPECODE");
        cd.sectorNo = rs.getString("SECTOR_CD");
        cd.interestPer = rs.getBigDecimal("INTEREST_PER");
        cd.commissionPer = rs.getBigDecimal("COMMISSION_PER");
        cd.fee = rs.getBigDecimal("FEE");
        cd.modExpDate = rs.getString("MOD_EXP_DATE");
        cd.sectorCode = rs.getString("SECTOR_CD");
        cd.approved = rs.getString("APPROVED");
        cd.classCode = rs.getString("CLASS_CD");
        cd.tranCharType = rs.getString("TRAN_CHAR_TYPE");
        cd.tranIntrestCharType = rs.getString("TRAN_INTREST_CHAR_TYPE");
        return cd;
    }

    public static List<CustomerData> newUserInfoLeasing3() throws SQLException {
        Connection connection = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<CustomerData> list = new LinkedList<>();
        logger.info("getting user list: newUserInformationLeasingSHeet3");
        try {
            connection = DB.getInstance().getConnection();
            ps = connection.prepareStatement(NEW_USER_INFO_LEASING_QUERY3);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(newUserInfoLeasingData3(rs));
            }
            return list;
        } finally {
            DB.getInstance().close(rs, ps, connection);
        }

    }

    private static CustomerData newUserInfoLeasingData3(ResultSet rs) throws SQLException {
        CustomerData cd = new CustomerData();

        cd.customerCode = rs.getString("CUSTOMER_CD");
        cd.startDate = rs.getDate("LEA_START_DATE");
        cd.dateTopay = rs.getDate("DATE_TOPAY");
        cd.amountTopay = rs.getBigDecimal("AMOUNT_TOPAY");
        cd.recInterest = rs.getBigDecimal("INTEREST_PAY");
        return cd;
    }

    private static CustomerData paymentLeasingData(ResultSet rs) throws SQLException {
        CustomerData cd = new CustomerData();
        cd.id = rs.getString("ID");
        cd.customerCode = rs.getString("CUSTOMER_CD");
        cd.loanDesc = rs.getString("LOAN_DESC");
        cd.bankNo = rs.getString("BANK_CD");
        cd.branchCode = rs.getString("BRANCH_CD");
        cd.isOrg = rs.getString("IS_ORG");
        cd.firstName = rs.getString("FIRST_NM");
        cd.lastName = rs.getString("LAST_NM");
        cd.isForeign = rs.getString("IS_FOREIGN");
        cd.birthday = rs.getString("BIRTHDAY");
        cd.advAmount = rs.getBigDecimal("ADV_AMOUNT");
        cd.balance = rs.getBigDecimal("BALANCE");
        cd.startDate = rs.getDate("LEA_START_DATE");
        cd.expDate = rs.getDate("EXP_DATE");
        cd.currTypeCode = rs.getString("CURR_TYPECODE");
        cd.sectorCode = rs.getString("SECTOR_CODE");
        cd.interestPer = rs.getBigDecimal("INTEREST_PER");
        cd.commissionPer = rs.getBigDecimal("COMMISSION_PER");
        cd.fee = rs.getBigDecimal("FEE");
        cd.modExpDate = rs.getString("MOD_EXP_DATE");
        cd.classCode = rs.getString("CLASS_CD");
        cd.approved = rs.getString("APPROVED");
        cd.tranCharType = rs.getString("TRAN_CHAR_TYPE");
        cd.tranIntrestCharType = rs.getString("TRAN_INTREST_CHAR_TYPE");
        cd.dateTopay = rs.getDate("DATE_TOPAY");
        cd.updateDate = rs.getString("UPDATE_DATE");
        cd.amountTopay = rs.getBigDecimal("AMOUNTTOPAY");
        cd.interestPay = rs.getBigDecimal("INTEREST_PAY");
        cd.address = rs.getString("ADDRESS");
        cd.regNo = rs.getString("REG_NO");
        cd.sectorNo = rs.getString("SECTOR_CD");
        cd.job = rs.getString("JOB");
        cd.compTypeCode = rs.getString("COMP_TYPE_CD");
        cd.compCeoFnm = rs.getString("COMP_CEO_FNM");
        cd.compCeoLnm = rs.getString("COMP_CEO_LNM");
        cd.compCeoIsForeign = rs.getString("COMP_CEO_IS_FOREIGN");
        cd.compCeReg = rs.getString("COMP_CEO_REG");

        return cd;
    }

    private static CustomerData paymentLeasingDataTermination(ResultSet rs) throws SQLException {
        CustomerData cd = new CustomerData();
        cd.id = rs.getString("ID");
        cd.customerCode = rs.getString("CUSTOMER_CD");
        cd.loanDesc = rs.getString("LOAN_DESC");
        cd.bankNo = rs.getString("BANK_CD");
        cd.branchCode = rs.getString("BRANCH_CD");
        cd.isOrg = rs.getString("IS_ORG");
        cd.firstName = rs.getString("FIRST_NM");
        cd.lastName = rs.getString("LAST_NM");
        cd.isForeign = rs.getString("IS_FOREIGN");
        cd.birthday = rs.getString("BIRTHDAY");
        cd.advAmount = rs.getBigDecimal("ADV_AMOUNT");
        cd.balance = rs.getBigDecimal("BALANCE");
        cd.startDate = rs.getDate("LEA_START_DATE");
        cd.expDate = rs.getDate("EXP_DATE");
        cd.currTypeCode = rs.getString("CURR_TYPECODE");
        cd.sectorCode = rs.getString("SECTOR_CODE");
        cd.interestPer = rs.getBigDecimal("INTEREST_PER");
        cd.commissionPer = rs.getBigDecimal("COMMISSION_PER");
        cd.fee = rs.getBigDecimal("FEE");
        cd.modExpDate = rs.getString("MOD_EXP_DATE");
        cd.classCode = rs.getString("CLASS_CD");
        cd.approved = rs.getString("APPROVED");
        cd.tranCharType = rs.getString("TRAN_CHAR_TYPE");
        cd.tranIntrestCharType = rs.getString("TRAN_INTREST_CHAR_TYPE");
        cd.dateTopay = rs.getDate("DATE_TOPAY");
        cd.updateDate = rs.getString("UPDATE_DATE");
        cd.amountTopay = rs.getBigDecimal("AMOUNTTOPAY");
        cd.interestPay = rs.getBigDecimal("INTEREST_PAY");
        cd.address = rs.getString("ADDRESS");
        cd.regNo = rs.getString("REG_NO");
        cd.sectorNo = rs.getString("SECTOR_CD");
        cd.job = rs.getString("JOB");
        cd.compTypeCode = rs.getString("COMP_TYPE_CD");
        cd.compCeoFnm = rs.getString("COMP_CEO_FNM");
        cd.compCeoLnm = rs.getString("COMP_CEO_LNM");
        cd.compCeoIsForeign = rs.getString("COMP_CEO_IS_FOREIGN");
        cd.compCeReg = rs.getString("COMP_CEO_REG");

        return cd;
    }

    private static CustomerData leasingClassChangeData(ResultSet rs) throws SQLException {
        CustomerData cd = new CustomerData();
        cd.id = rs.getString("ID");
        cd.customerCode = rs.getString("CUSTOMER_CD");
        cd.loanDesc = rs.getString("LOAN_DESC");
        cd.bankNo = rs.getString("BANK_CD");
        cd.branchCode = rs.getString("BRANCH_CD");
        cd.isOrg = rs.getString("IS_ORG");
        cd.firstName = rs.getString("FIRST_NM");
        cd.lastName = rs.getString("LAST_NM");
        cd.isForeign = rs.getString("IS_FOREIGN");
        cd.birthday = rs.getString("BIRTHDAY");
        cd.advAmount = rs.getBigDecimal("ADV_AMOUNT");
        cd.balance = rs.getBigDecimal("BALANCE");
        cd.startDate = rs.getDate("LEA_START_DATE");
        cd.expDate = rs.getDate("EXP_DATE");
        cd.currTypeCode = rs.getString("CURR_TYPECD");
        cd.sectorCode = rs.getString("SECTOR_CODE");
        cd.interestPer = rs.getBigDecimal("INTEREST_PER");
        cd.commissionPer = rs.getBigDecimal("COMMISSION_PER");
        cd.fee = rs.getBigDecimal("FEE");
        cd.modExpDate = rs.getString("MOD_EXP_DATE");
        cd.classCode = rs.getString("CLASS_CD");
        cd.approved = rs.getString("APPROVED");
        cd.tranCharType = rs.getString("TRAN_CHAR_TYPE");
        cd.tranIntrestCharType = rs.getString("TRAN_INTREST_CHAR_TYPE");
        cd.dateTopay = rs.getDate("DATE_TOPAY");
        cd.updateDate = rs.getString("UPDATE_DATE");
        cd.amountTopay = rs.getBigDecimal("AMOUNT_TOPAY");
        cd.interestPay = rs.getBigDecimal("INTEREST_PAY");
        cd.address = rs.getString("ADDRESS");
        cd.regNo = rs.getString("REG_NO");
        cd.sectorNo = rs.getString("SECTOR_CD");
        cd.job = rs.getString("JOB");
        cd.compTypeCode = rs.getString("COMP_TYPE_CD");
        cd.compCeoFnm = rs.getString("COMP_CEO_FNM");
        cd.compCeoLnm = rs.getString("COMP_CEO_LNM");
        cd.compCeoIsForeign = rs.getString("COMP_CEO_IS_FOREIGN");
        cd.compCeReg = rs.getString("COMP_CEO_REG");

        return cd;
    }

    private static CustomerData receivableData(ResultSet rs) throws SQLException {
        CustomerData cd = new CustomerData();
        cd.id = rs.getString("ID");
        cd.customerCode = rs.getString("CUSTOMER_CD");
        cd.loanDesc = rs.getString("LOAN_DESC");
        cd.bankNo = rs.getString("BANK_CD");
        cd.branchCode = rs.getString("BRANCH_CD");
        cd.isOrg = rs.getString("IS_ORG");
        cd.firstName = rs.getString("FIRST_NM");
        cd.lastName = rs.getString("LAST_NM");
        cd.isForeign = rs.getString("IS_FOREIGN");
        cd.birthday = rs.getString("BIRTHDAY");
        cd.balance = rs.getBigDecimal("BALANCE");
        cd.advAmount = rs.getBigDecimal("ADV_AMOUNT");
        cd.startDate = rs.getDate("REC_START_DATE");
        cd.expDate = rs.getDate("EXP_DATE");
        cd.currTypeCode = rs.getString("CURR_TYPECODE");
        cd.type = rs.getString("TYPE");
        cd.classCode = rs.getString("LOAN_CLASSCODE");
        cd.approved = rs.getString("APPROVED");
        cd.modExpDate = rs.getString("MOD_EXP_DATE");
        cd.tranCharType = rs.getString("TRAN_CHAR_TYPE");
        cd.tranIntrestCharType = rs.getString("TRAN_INTREST_CHAR_TYPE");
        cd.dateTopay = rs.getDate("DATE_TOPAY");
        cd.updateDate = rs.getString("UPDATE_DATE");
        cd.amountTopay = rs.getBigDecimal("AMOUNTTOPAY");
        cd.recInterest = rs.getBigDecimal("REC_INTEREST");
        cd.address = rs.getString("ADDRESS");
        cd.regNo = rs.getString("REG_NO");
        cd.sectorNo = rs.getString("SECTOR_CD");
        cd.job = rs.getString("JOB");
        cd.compTypeCode = rs.getString("COMP_TYPE_CD");
        cd.compCeoFnm = rs.getString("COMP_CEO_FNM");
        cd.compCeoLnm = rs.getString("COMP_CEO_LNM");
        cd.compCeoIsForeign = rs.getString("COMP_CEO_IS_FOREIGN");
        return cd;
    }

}
