package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanAdditionalDetails extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long portLoanDetailsId;
    String delLoanId;
    @Type(type = "json")
    @Column(columnDefinition = "text")
    Set<AdditionalColumns> additionalColumnsList = new HashSet<>();

    public PortLoanAdditionalDetails(Long portLoanDetailsId, String delLoanId, Set<AdditionalColumns> additionalColumnsList) {
        this.portLoanDetailsId = portLoanDetailsId;
        this.delLoanId = delLoanId;
        this.additionalColumnsList = additionalColumnsList;
    }

}
