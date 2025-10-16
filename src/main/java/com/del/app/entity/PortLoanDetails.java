package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.AttachmentDTO;
import com.del.app.dto.CommentsDTO;
import com.del.app.dto.PortLoanDetailsDTO;
import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.hibernate.annotations.CascadeType.ALL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanDetails extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    Long portfolioDetailsId;
    String delLoanId;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String portfolioNumber; //CC
    String restructured; //DD
    String eSeqNo; //EEEEE
    @Enumerated(EnumType.STRING)
    AssignedStatus assignedStatus = AssignedStatus.UNASSIGNED;
    @Enumerated(EnumType.STRING)
    LoanStatus loanStatus;
    @Enumerated(EnumType.STRING)
    LoanSubStatus loanSubStatus;
    BigDecimal portfolioVersion;

    String portfolioName;
    //excel records
    Long delId; //FFFF
    String lenderId;
    String gender;
    Date dateOfLoanDisbursal;
    BigDecimal initialLoanAmount;
    BigDecimal principalOutstanding;
    BigDecimal amountOutstandingOnDate;
    Date dateOfLastPayment;
    Long zipcode;
    Long portJobDetailsId;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<String> fileLinks;
    @OneToMany(fetch = FetchType.LAZY)
    @Cascade(ALL)
    List<Comments> comments;
    Boolean isActive;
    Boolean isDelLoan = Boolean.FALSE;
    BigDecimal amountCollected = new BigDecimal(0);
    BigDecimal amountRecoveredByLender;

    public PortLoanDetailsDTO getPortLoanDetailsDTO() {
        List<CommentsDTO> commentsDTOList = comments.stream().map(paramComment -> new CommentsDTO(paramComment.getId(),
                paramComment.getComment(), paramComment.getAttachments().stream().map(attachment -> new AttachmentDTO(attachment.getId(),attachment.getFilename(),Boolean.TRUE)).collect(Collectors.toList()))).collect(Collectors.toList());

        return new PortLoanDetailsDTO(id, userId, portfolioDetailsId, delLoanId, lenderCode, intermediaryCode,
                portfolioNumber, restructured, eSeqNo, assignedStatus, loanStatus, loanSubStatus, portfolioVersion,
                portfolioName,delId, lenderId, gender,dateOfLoanDisbursal,initialLoanAmount,principalOutstanding,
                amountOutstandingOnDate,dateOfLastPayment,zipcode, portJobDetailsId, isActive,isDelLoan,amountCollected,commentsDTOList, fileLinks
        );
    }
}



