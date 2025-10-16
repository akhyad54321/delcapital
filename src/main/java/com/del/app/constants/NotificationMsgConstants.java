package com.del.app.constants;

public class NotificationMsgConstants {
    /** OTP */
    public static final String TARGET_NAME="$EMAIL$";
    public static final String TARGET_OTP="$OTP$";
    public static final String OTP="OTP";
    public static final String TRY_AFTER="Try After ";
    public static final String MINUTES=" minutes";
    public static final int OTP_GENERATION_LOW_KEY = 100000;
    public static final int OTP_GENERATION_HIGH_KEY = 1000000;


    /** Mail Content */
    public static final String MAIL_SUBJECT_SECURITY_CODE_SENT_EMAIL_ID = "DelCapital Security Code Request";
    public static final String MAIL_SUBJECT_NOC_SENT_EMAIL_ID = "DelCapital NOC Send";
    public static final String MAIL_SUBJECT_USERNAME_AND_PASSWORD_SENT_EMAIL_ID = "DelCapital Credentials";
    public static String MAIL_BODY_SECURITY_CODE_SENT_EMAIL_ID = "<b>Hey $Name$ </b>,<br> Your One Time Password is $OTP$";
    public static String MAIL_BODY_USERNAME_PASSWORD_SENT_EMAIL_ID = "<b> Hey $Name$ </b>,<br> Your Username is $USERNAME$ and Password is $PASSWORD$ <br> Thanks";
    public static final String MAIL_SUBJECT_SETTLEMENT_OFFER_SENT_EMAIL_ID = "DelCapital SETTLEMENT OFFER Send";


    /** Notification */
    public static final String CONSTANT_1 = "$Del_Request_No$ has been assigned to you.";
    public static final String CONSTANT_2 = "$Admin_Username$ edited $Del_Unique_ID$ on $30-03-2023$ at $12:30:23 PM$";
    public static final String CONSTANT_3 = "$Admin_User_Name$ has requested for password change with request no $Del_Request_No$. $Admin_User_Name$ has requested for Designation change with request no $Del_Request_NO$. $Admin_User_Name$ has requested for Name change with request no $Request_No$";
    public static final String CONSTANT_4 = "New Portfolio $Portfolio_Name$ and $Portfolio_No$ has been added to the system on $Date$ at $Time_Stamps$";
    public static final String CONSTANT_5 = "New Portfolio $Portfolio_Name$ and $Portfolio_No$ has been assigned to you by $Super_admin_Username$ on $Date$ at $Time_Stamps$";
    public static final String CONSTANT_6 = "New Portfolio $Portfolio_Name$ and $Portfolio_No$ has been assigned/Unassigned to you by $Admin_Username$ on $Date$ at $Time_Stamps$";
    public static final String CONSTANT_7 = "$Admin_Username$ has been assigned to you on $30-03-2023$ at $12:30:23 PM$";
    public static final String CONSTANT_8 = "$Team_Leader$ has been assigned to you on $30-03-2023$ at $12:30:23 PM$";



}
