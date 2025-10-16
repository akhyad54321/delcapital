package com.del.app.dto;

import com.del.app.enums.JobStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanAssigneeJobDetailsDTO {
    Long id;
    JobStatus jobStatus;
    Long portfolioDetailsId;
    Long totalLoansAssigned;
    Long totalLoansSelected;
    Boolean displayStatus;
    Long masterPortfolioId;
}