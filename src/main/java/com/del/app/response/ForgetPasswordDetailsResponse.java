package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ForgetPasswordDetailsResponse {

    String delRequestNumber;
    String firstName;
    String lastName;
    String username;
    String email;
    Long mobileNumber;
    String userRole;

}
