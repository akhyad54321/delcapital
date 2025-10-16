package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanAdditionalDetailsTemp extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String delLoanId;
    Long portLoanDetailsTempId;
    @Type(type = "json")
    @Column(columnDefinition = "text")
    Set<AdditionalColumns> additionalColumnsList = new HashSet<>();
    Boolean loanDetailSaved = Boolean.FALSE;
    String portfolioName;
    String portfolioNumber;
    BigDecimal portfolioVersion;

}
