package com.del.app.response;

import com.del.app.enums.PortUploadType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioDetailsResponse {
    Long portfolioDetailsId;
    String portfolioName;
    String portfolioNumber;
    Date uploadedDate;
    Date executionDate;
    Long noOfSuccessAccounts;
    BigDecimal purchasedAmount;
    BigDecimal collectedAmount;
    Long unAssignedAccount;
    Long assignedAccount;
    BigDecimal version;
    Boolean isActive;
    PortUploadType uploadType;
    Long portjobDetailsId;
    Long portfolioApprovalId;
    Date lastModifiedDate;
    Long masterPortfolioId;
    Long noOfErrorRecords;
    Long noOfDuplicateRecords;
    String intermediaryCode;

    public PortfolioDetailsResponse(Long portfolioDetailsId, String portfolioName, String portfolioNumber, Date uploadedDate, Date executionDate, Long noOfSuccessAccounts, BigDecimal version, Boolean isActive, PortUploadType uploadType, BigDecimal collectedAmount, Long masterPortfolioId) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.uploadedDate = uploadedDate;
        this.executionDate = executionDate;
        this.noOfSuccessAccounts = noOfSuccessAccounts;
        this.version = version;
        this.isActive = isActive;
        this.uploadType = uploadType;
        this.collectedAmount = collectedAmount;
        this.masterPortfolioId = masterPortfolioId;
    }
    public PortfolioDetailsResponse(Long portfolioDetailsId, String portfolioName, String portfolioNumber, Date uploadedDate, Date executionDate, Long noOfSuccessAccounts, Long assignedAccount, BigDecimal version, Boolean isActive, Date lastModifiedDate, BigDecimal collectedAmount, Long masterPortfolioId) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.uploadedDate = uploadedDate;
        this.executionDate = executionDate;
        this.noOfSuccessAccounts = noOfSuccessAccounts;
        this.assignedAccount = assignedAccount;
        this.version = version;
        this.isActive = isActive;
        this.lastModifiedDate = lastModifiedDate;
        this.collectedAmount = collectedAmount;
        this.masterPortfolioId = masterPortfolioId;
    }

    public PortfolioDetailsResponse(Long portfolioDetailsId, String portfolioName, String portfolioNumber, Date uploadedDate, Date executionDate, BigDecimal version, Boolean isActive, Long portjobDetailsId, Long portfolioApprovalId, Long noOfSuccessAccounts) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.uploadedDate = uploadedDate;
        this.executionDate = executionDate;
        this.version = version;
        this.isActive = isActive;
        this.portjobDetailsId = portjobDetailsId;
        this.portfolioApprovalId = portfolioApprovalId;
        this.noOfSuccessAccounts = noOfSuccessAccounts;
    }

    public PortfolioDetailsResponse(Long portfolioDetailsId, String portfolioName, String portfolioNumber, Date uploadedDate, Date executionDate, BigDecimal version, Boolean isActive, Long portJobDetailsId, Long portfolioApprovalId, Long noOfSuccessAccounts, PortUploadType uploadType, Long noOfErrorRecords, Long noOfDuplicateRecords, String intermediaryCode) {
        this.portfolioDetailsId = portfolioDetailsId;
        this.portfolioName = portfolioName;
        this.portfolioNumber = portfolioNumber;
        this.uploadedDate = uploadedDate;
        this.executionDate = executionDate;
        this.version = version;
        this.isActive = isActive;
        this.portjobDetailsId = portJobDetailsId;
        this.portfolioApprovalId = portfolioApprovalId;
        this.noOfSuccessAccounts = noOfSuccessAccounts;
        this.uploadType = uploadType;
        this.noOfErrorRecords = noOfErrorRecords;
        this.noOfDuplicateRecords = noOfDuplicateRecords;
        this.intermediaryCode = intermediaryCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PortfolioDetailsResponse that = (PortfolioDetailsResponse) o;
        return Objects.equals(portfolioDetailsId, that.portfolioDetailsId) && Objects.equals(portfolioName, that.portfolioName) && Objects.equals(portfolioNumber, that.portfolioNumber) && Objects.equals(uploadedDate, that.uploadedDate) && Objects.equals(executionDate, that.executionDate) && Objects.equals(noOfSuccessAccounts, that.noOfSuccessAccounts) && Objects.equals(purchasedAmount, that.purchasedAmount) && Objects.equals(collectedAmount, that.collectedAmount) && Objects.equals(unAssignedAccount, that.unAssignedAccount) && Objects.equals(assignedAccount, that.assignedAccount) && Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(portfolioDetailsId, portfolioName, portfolioNumber, uploadedDate, executionDate, noOfSuccessAccounts, purchasedAmount, collectedAmount, unAssignedAccount, assignedAccount, version);
    }
}
