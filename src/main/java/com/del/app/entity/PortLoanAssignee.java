package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.response.PortLoanAssigneeResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanAssignee extends Auditable<String> {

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

    public PortLoanAssigneeResponse getPortLoanAssigneeResponse(Long portLoanDetailsId, String assignedTo, String assignedBy, Date assignedDate){
       return new PortLoanAssigneeResponse( portLoanDetailsId,  assignedTo, assignedBy,  assignedDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PortLoanAssignee that = (PortLoanAssignee) o;
        return Objects.equals(portfolioName, that.portfolioName) && Objects.equals(portfolioNumber, that.portfolioNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(portfolioName, portfolioNumber);
    }
}
