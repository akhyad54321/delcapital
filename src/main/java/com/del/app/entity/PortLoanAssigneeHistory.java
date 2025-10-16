package com.del.app.entity;

import com.del.app.audit.Auditable;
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
@Entity
public class PortLoanAssigneeHistory extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long assignToUserId;
    Long assignByUserId;
    Long portLoanDetailsId;
    Long portfolioDetailsId;
    String portfolioName;
    String portfolioNumber;
    String comments;

    public PortLoanAssigneeHistory(PortLoanAssignee portLoanAssignee) {
        this.assignToUserId = portLoanAssignee.getAssignToUserId();
        this.assignByUserId = portLoanAssignee.getAssignByUserId();
        this.portLoanDetailsId = portLoanAssignee.getPortLoanDetailsId();
        this.portfolioDetailsId = portLoanAssignee.getPortfolioDetailsId();
        this.portfolioName = portLoanAssignee.getPortfolioName();
        this.portfolioNumber = portLoanAssignee.getPortfolioNumber();
        this.comments = portLoanAssignee.getComments();
    }
}
