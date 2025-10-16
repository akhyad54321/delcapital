package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeProfileDetailsRequest {

    @Pattern(regexp = "^(|\\d{10})$", message = "Mobile number should not be empty or have 10 digits")
    @Size(min = 0, max = 10, message = "Mobile number should not be empty or have 10 digits")
    String mobileNumber;
    @Pattern(regexp = "^[a-zA-Z ]*$", message = "Enter valid Location")
    String location;
    @NotEmpty(message = "Reason should not be empty")
    @Size(max = 1000)
    String reason;


}
