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
public class UserProfileRequestResponse {
    Long userId;
    Long mobileNumber;
    String location;
    String delRequestNumber;
    String reason;
    String firstName;
    String lastName;
    String role;
    String username;
}
