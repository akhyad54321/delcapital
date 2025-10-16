package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortfolioApprovalDTO;
import com.del.app.enums.ApprovalStatus;
import com.del.app.enums.JobStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortfolioApproval extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long portfolioDetailsId;
    @Enumerated(EnumType.STRING)
    ApprovalStatus status;
    String delRequestNumber;
    @Enumerated(EnumType.STRING)
    JobStatus uploadStatus = JobStatus.INPROGRESS;

    public PortfolioApproval(String createdBy, Long portfolioDetailsId, ApprovalStatus status) {
        this.createdBy = createdBy;
        this.portfolioDetailsId = portfolioDetailsId;
        this.status = status;
    }

    public PortfolioApprovalDTO getPortfolioApprovalDTO(){
        return new PortfolioApprovalDTO(id, portfolioDetailsId, status);
    }
}

