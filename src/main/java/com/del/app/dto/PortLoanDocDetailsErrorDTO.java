package com.del.app.dto;

import com.del.app.entity.ErrorReasons;
import com.del.app.enums.UploadErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanDocDetailsErrorDTO {
    String id;
    Long portfolioDetailsId;
    Long portJobDetailsId;
    String delLoanId;
    String lenderId;
    String fileLink;
    List<ErrorReasons> errorReasons;
    String portfolioName;
    UploadErrorType uploadErrorType;
}
