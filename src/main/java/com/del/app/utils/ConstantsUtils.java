package com.del.app.utils;

public class ConstantsUtils {
    public static final String PORT_LOAN_DETAILS_ID = "portLoanDetailsId";
    public static final String PORTFOLIO_NUMBER = "portfolioNumber";
    public static final String ISACTIVE = "isActive";
    public static final Integer BATCH_SIZE = 10000;
    public static final String PORTFOLIO_NAME = "portfolioName";
    public static final Integer NO_OF_PORTFOLIO_EXCEL_COLUMNS = 46;
    public static final Integer NO_OF_PAYMENT_GATEWAY_EXCEL_COLUMNS = 47;
    public static final Integer NO_OF_PAYMENT_DIRECT_TRANSFER_EXCEL_COLUMNS = 7;
    public static final Integer NO_OF_PAYMENT_ORIGINAL_LENDER_EXCEL_COLUMNS = 16;
    public static final Integer NO_OF_PAYMENT_ACCOUNT_STATEMENT_EXCEL_COLUMNS = 5;

    public static final Long ZERO = 0L;
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String PORTFOLIO_LOAN_NOT_FOUND = "Portfolio Loan not Found";
    public static final String PORTFOLIO_LOAN_ASSINEE_NOT_FOUND = "Portfolio Loan assignee not Found";
    public static final String ASSIGN_TO_USER_ID = "assignToUserId";
    public static final String NUMBER_FORMATTER = "%02d";
    public static final String DEL_LOAN_ID = "delLoanId";
    public static final String ASSIGNED_STATUS = "assignedStatus";
    public static final Integer MAX_LIMIT = 99;
    public static final String PORTFOLIO_NAME_REGEX = "[a-zA-Z]+";
    public static final String PORTFOLIO_NUMBER_REGEX = "\\d{2}";
    public static final String VERSION_REGEX = "^-?\\d+(\\.\\d+)?$";
    public static final String ESCALATION_ONE = "01";
    public static final String VERSION_INCREMENT_VALUE = "0.01";

    public static final String[] dateFormats = {
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "yyyy/MM/dd",
            "MMMM d, yyyy",
            "d/M/yyyy",
            "yyyy/M/d",
            "ddMMMyyyy",
            "yyyyMMMdd",
            "d MMMM, yyyy",
            "yyyy, MMMM dd",
            "yyyy-MMM-dd",
            "dd-MMM-yyyy",
            "dd MMMM, yyyy",
            "dd MMM, yyyy",
            "yyyy, MMM dd",
            "ddMMyyyy"
    };
    public static final String EMPTY = "";

    public static final String PORT_EXCEL_DATE_FORMAT = "ddMMyyyy";

    /*REGEX STRING LITERALS*/
    public static final String ALL_ASCII_CHARS_REGEX = "^[\\x00-\\x7F]+$";
    public static final String DRIVING_LICENSE_REGEX = "^[A-Z]{2}\\d{13}$";
    public static final String PAN_CARD_REGEX = "^[A-Z]{5}\\d{4}[A-Z]$";
    public static final String SPECIAL_CHARS1_REGEX = "[^a-zA-Z0-9]";
    public static final String SPECIAL_CHARS2_REGEX = "[^A-Z0-9]";
    public static final String PASSPORT_NUMBER_REGEX = "^[\\x00-\\x7F]{8}$";
    public static final String AADHAR_CARD_NUMBER_REGEX = "^[2-9]\\d{11}$";
    public static final String CHARS_REGEX = "[^0-9]+";
    public static final String DATE_REGEX = "^\\d{4}-\\d{2}-\\d{2}$";
    public static final String YES_NO_REGEX = "^(?i)(yes|no)$";
    public static final String DECIMAL_NUMBER_REGEX = "^\\d*\\.?\\d+$";
    public static final String ALL_ALPHA_WHITESPACE_REGEX = "^[A-Za-z\\s]+$";
    public static final String BUREAU_REPORT_REGEX = "^(?i)(Open|Sold|Settled|Closed)$";
    public static final String FOUR_DIGITS_REGEX = "\\d{4}";
    public static final String GENDER_REGEX = "(?i)^(male|female|others)$";
    public static final String DECIMAL_WITHOUT_ZEROS_REGEX = "^(?!-?0*(?:\\.0*)?$)(?=\\d*[.])?(?!0\\d{7})(?!0\\d{0,6}[1-9])\\d{1,6}(\\.\\d+)?$";
    public static final String DECIMAL_WITH_ZEROS_REGEX ="^(?!-)(?=\\d+\\.\\d*$|^\\d{1,6}$)\\d+(\\.\\d*)?$";
    public static final String ZIPCODE_REGEX = "^\\d{6}$";
    public static final String CUSTOM_NAME_REGEX = "^(?=.*\\b\\w{3,}\\b).{1,130}$";
    public static final String CUSTOM_ADDRESS_REGEX = "^[\\x00-\\x7F]{1,200}$";
    public static final String PHONE_NUMBER_REGEX = "^(?:\\+\\d{10,}(?:-\\d{1,9})?|[0-9-]{10,})$";
    public static final String LOAN_TENURE_REGEX = "^\\d{1,3}$";
    public static final String LOAN_INTEREST_REGEX = "^-?\\d{1,5}(\\.\\d+)?$";
    public static final String NUMERIC_REGEX = "\\d+";
    public static final String ASCII_OR_YES_NO_OR_LINK_REGEX = "^[\\x00-\\x7F]+$|^(?i)(yes|no)$|^https?://(?:\\w+\\.)+\\w+(?:/\\S*)?$";
    public static final String MAIL_ID_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+{1,70}$";
    public static final String RATION_CARD_NUMBER_REGEX ="^\\d{10}$";
    public static final String EMPTY_STRING = "";
    public static final String VOTER_ID_REGEX = "^[A-Z]{3}[0-9]{7}$";
    public static final String NAME_REGEX = "^[A-Za-z ]+$";
    public static final String DELCAPITAL_DEFAULT = "00";
    public static final String DELCAPITAL_PORTFOLIO = "DELCAPITAL";
    public static final Long DELCAPITAL_DEL_ID = 9999L;
    public static final String PORT_JOB_DETAILS_ID = "portJobDetailsId";
    public static final String UPLOAD_ERROR_TYPE = "uploadErrorType";
    public static final String MASK_REGEX = "(?s)(.*)(.{4})";
    public static final String HISTORY =  "history";
    public static final String ALPHANUMERIC_REGEX =  "^[a-zA-Z0-9]*$";

}
