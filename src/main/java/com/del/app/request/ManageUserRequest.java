package com.del.app.request;

import com.del.app.enums.RoleType;
import com.del.app.enums.UserStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ManageUserRequest {
    Pageable pageable;
    String username;
    List<Boolean> userStatusList;
    List<RoleType> roleType;
    List<UserStatus> assignedStatusList;
    String firstname;
    String lastname;
    String email;
    Long mobileNumber;
    String parentUsername;
}
