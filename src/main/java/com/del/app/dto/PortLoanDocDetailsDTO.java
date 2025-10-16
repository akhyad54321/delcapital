package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanDocDetailsDTO {

    String id;
    Long portfolioDetailsId;
    Long portJobDetailsId;
    String delLoanId;
    String lenderId;
    List<String> fileLinks;
    String portfolioName;
}
