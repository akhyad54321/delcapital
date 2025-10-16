package com.del.app.response;

import com.del.app.enums.RoleType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ForgotPasswordResponse {
    String emailUuid;
    String SMSUuid;
    String delRequestNumber;
    RoleType roleType;
    String mobileNumber;
    String emailId;

    public ForgotPasswordResponse(String emailUuid, String SMSUuid, String delRequestNumber, RoleType roleType) {
        this.emailUuid = emailUuid;
        this.SMSUuid = SMSUuid;
        this.delRequestNumber = delRequestNumber;
        this.roleType = roleType;
    }
}
