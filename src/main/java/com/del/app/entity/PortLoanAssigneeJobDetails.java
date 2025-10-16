package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.MasterDTO;
import com.del.app.dto.PortLoanAssigneeJobDetailsDTO;
import com.del.app.enums.JobStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanAssigneeJobDetails extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Enumerated(EnumType.STRING)
    JobStatus jobStatus = JobStatus.INPROGRESS;
    Long portfolioDetailsId;
    Long totalLoansAssigned;
    Long totalLoansSelected;
    Boolean displayStatus = Boolean.TRUE;
    Long masterPortfolioId;

    public PortLoanAssigneeJobDetails(JobStatus jobStatus, Long portfolioDetailsId, Long totalLoansAssigned, Long totalLoansSelected, Long masterPortfolioId) {
        this.jobStatus = jobStatus;
        this.portfolioDetailsId = portfolioDetailsId;
        this.totalLoansAssigned = totalLoansAssigned;
        this.totalLoansSelected = totalLoansSelected;
        this.masterPortfolioId = masterPortfolioId;
    }

    public PortLoanAssigneeJobDetailsDTO getPortLoanAssigneeJobDetailsDTO() {
        return new PortLoanAssigneeJobDetailsDTO(id, jobStatus, portfolioDetailsId, totalLoansAssigned, totalLoansSelected, displayStatus, masterPortfolioId);
    }
}
