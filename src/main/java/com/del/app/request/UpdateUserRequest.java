package com.del.app.request;

import com.del.app.enums.RoleType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.lang.Nullable;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateUserRequest {

    @NotEmpty(message = "Enter valid First Name")
    @Pattern(regexp = "^[a-zA-Z]*$", message = "Enter valid First Name")
    String firstname;

    @NotEmpty(message = "Enter valid Last Name")
    @Pattern(regexp = "^[a-zA-Z]*$", message = "Enter valid Last Name")
    String lastname;

    @NotEmpty(message = "Enter valid Gender")
    @Pattern(regexp = "Male|Female|Others", message = "Invalid Gender")
    String gender;

    @NotNull(message = "Enter valid Mobile Number")
    @Pattern(regexp = "^[6789]\\d{9}$", message = "Mobile number should contain 10 digits")
    String mobileNumber;

    @Pattern(regexp = "(^((?!\\.)[\\w-_.]*[^.])(@\\w+)(\\.\\w+(\\.\\w+)?[^.\\W])$)", message = "Enter valid Email-Id")
    @NotEmpty(message = "Enter valid Email-Id")
    String email;

    @NotEmpty(message = "Enter valid Location")
    @Pattern(regexp = "^[a-zA-Z ]*$", message = "Enter valid Location")
    String location;

    @NotEmpty(message = "Enter valid username")
    String username;

    @NotNull(message = "Enter valid Permission")
    List<UserPermissionRequest> permissionIdList = new ArrayList<>();

    Boolean isActive = Boolean.TRUE;

    @Nullable
    RoleType updatedRoleType;

    @Nullable
    Long mappingAdminId;

    @Nullable
    Long parentUserId;
}
