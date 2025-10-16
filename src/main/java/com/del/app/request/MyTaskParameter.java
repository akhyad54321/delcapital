package com.del.app.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MyTaskParameter {

    @NotEmpty(message = "TaskType cannot be Empty")
    @Pattern(regexp = "ALL|CUSTOMER_SUPPORT|PAYMENT_SUPPORT|GENERAL_INQUIRY|DATA_SUPPORT|OTHERS", message = "Invalid TaskType")
    String taskType;
    @NotEmpty(message = "Description cannot be empty")
    @Pattern(regexp = "^[a-zA-Z0-9]{1,1000}$", message = "Description Should Only Contains Alphanumeric characters")
    String description;
    @NotEmpty(message = "User id cannot be empty")
    String userId;
    MultipartFile[] files;
}


