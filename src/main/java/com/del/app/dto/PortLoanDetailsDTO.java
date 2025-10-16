package com.del.app.dto;

import com.del.app.enums.AssignedStatus;
import com.del.app.enums.LoanStatus;
import com.del.app.enums.LoanSubStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortLoanDetailsDTO {
    Long id;
    Long userId;
    Long portfolioDetailsId;
    String delLoanId;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String portfolioNumber; //CC
    String restructured; //DD
    String eSeqNo; //EEEEE
    AssignedStatus assignedStatus;
    LoanStatus loanStatus;
    LoanSubStatus loanSubStatus;
    BigDecimal portfolioVersion;
    String portfolioName;
    BigDecimal amountCollected;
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
    Boolean isActive;
    Boolean isDelLoan;
    List<String> fileLinks;
    PortLoanDetailsInfoDTO portLoanDetailsInfoDTO;
    PortLoanEscalationDTO portLoanEscalationDTO;
    List<CommentsDTO> commentsDTOList;
    Boolean isMailAttachmentSent = Boolean.FALSE;
    BigDecimal amountRecoveredByLender;

    public PortLoanDetailsDTO(Long id, Long userId, Long portfolioDetailsId, String delLoanId, String lenderCode, String intermediaryCode, String portfolioNumber, String restructured, String eSeqNo, AssignedStatus assignedStatus, LoanStatus loanStatus, LoanSubStatus loanSubStatus, BigDecimal portfolioVersion, String portfolioName,
    Long delId, String lenderId, String gender, Date dateOfLoanDisbursal, BigDecimal initialLoanAmount, BigDecimal principalOutstanding, BigDecimal amountOutstandingOnDate, Date dateOfLastPayment, Long zipcode, Long portJobDetailsId, Boolean isActive,Boolean isDelLoan,BigDecimal amountCollected,List<CommentsDTO> commentsDTOList,List<String> fileLinks) {
        this.id = id;
        this.userId = userId;
        this.portfolioDetailsId = portfolioDetailsId;
        this.delLoanId = delLoanId;
        this.lenderCode = lenderCode;
        this.intermediaryCode = intermediaryCode;
        this.portfolioNumber = portfolioNumber;
        this.restructured = restructured;
        this.eSeqNo = eSeqNo;
        this.assignedStatus = assignedStatus;
        this.loanStatus = loanStatus;
        this.loanSubStatus = loanSubStatus;
        this.portfolioVersion = portfolioVersion;
        this.portfolioName = portfolioName;
        this.delId = delId;
        this.lenderId = lenderId;
        this.gender = gender;
        this.dateOfLoanDisbursal = dateOfLoanDisbursal;
        this.initialLoanAmount = initialLoanAmount;
        this.principalOutstanding = principalOutstanding;
        this.amountOutstandingOnDate = amountOutstandingOnDate;
        this.dateOfLastPayment = dateOfLastPayment;
        this.zipcode = zipcode;
        this.portJobDetailsId = portJobDetailsId;
        this.isActive = isActive;
        this.isDelLoan = isDelLoan;
        this.amountCollected = amountCollected;
        this.commentsDTOList = commentsDTOList;
        this.fileLinks = fileLinks;
    }
}
