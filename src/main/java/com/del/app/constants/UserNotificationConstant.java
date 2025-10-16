package com.del.app.constants;

import java.security.PublicKey;

public class UserNotificationConstant {
    public static final String ADD_USER = "New User $USERNAME1$ with role $ROLE_NAME1$ is created by $CREATOR_USERNAME$";
    public static final String USERNAME1 = "$USERNAME1$";
    public static final String ROLE_NAME1 = "$ROLE_NAME1$";
    public static final String CREATOR_USERNAME = "$CREATOR_USERNAME$";
    public static final String UPDATE_USER = "$USER_NAME$ has updated the User Profile of $USERNAME1$";
    public static final String USER_NAME = "$USER_NAME$";
    public static final String FILE_NAME = "$FILE_NAME$";
    public static final String USER_DETAILS = "UserDetails";
    public static final String ADD_NOTIFICATION = "$FILE_NAME$ has been exported by $USER_NAME$";
    public static final String USER_STATUS = "$USER_NAME$ has updated user status of $USERNAME1$";
    public static final String USER_ASSIGN_STATUS = "User Assign Status has been changed by $USER_NAME$";
    public static final String LOAN_ASSIGNED_STATUS = "DelLoanId- $LOAN_ID$ has been assigned to $USERNAME1$ by $CREATOR_USERNAME$ ";
    public static final String LOAN_ID = "$LOAN_ID$";
    public static final String ADD_COMMENT = "New Comment is Added by $CREATOR_USERNAME$ against $DEL_LOAN_ID$";
    public static final String DEL_LOAN_ID = "$DEL_LOAN_ID$";
    public static final String REQUEST_ASSIGN = "Request No : $DEL_REQUEST_NUMBER$ has been assigned to $USER_NAME$ by $USERNAME1$";
    public static final String DEL_REQUEST_NUMBER = "$DEL_REQUEST_NUMBER$";
    public static final String CHANGE_TASK_REQUEST_STATUS = "$REQUEST_TYPE$ has been $STATUS$ by the $APPROVED_BY_USERNAME$ against the $DEL_REQUEST_NUMBER$";
    public static final String REQUEST_TYPE = "$REQUEST_TYPE$";
    public static final String STATUS = "$STATUS$";
    public static final String APPROVED_BY_USERNAME = "$APPROVED_BY_USERNAME$";
    public static final String TASK_REQUEST_CREATED = "$REQUEST_TYPE$ has been created by $CREATOR_USERNAME$ and Del Request Number is $DEL_REQUEST_NUMBER$";
    public static final String PAYMENT_FILE_UPLOADED = "$TEMPLATE_TYPE$ template has been uploaded by $CREATOR_USERNAME$";
    public static final String TEMPLATE_TYPE = "$TEMPLATE_TYPE$";
    public static final String TASK_REQUEST_ADD_COMMENT = "New Comment is Added by $CREATOR_USERNAME$ against $DEL_REQUEST_NUMBER$";
    public static final String ALL_LOAN_ASSIGNED_STATUS = " $NO_OF_ACCOUNTS$ accounts in $PORTFOLIO_NAME$ portfolio has been assigned to you by $CREATOR_USERNAME$ ";
    public static final String NO_OF_ACCOUNTS = "$NO_OF_ACCOUNTS$";
    public static final String PORTFOLIO_NAME = "$PORTFOLIO_NAME$";
    public static final String USER_MOBILE_COUNTRY_CODE = "+91";
}
