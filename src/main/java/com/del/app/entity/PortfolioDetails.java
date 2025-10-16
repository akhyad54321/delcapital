package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortfolioDetailsDTO;
import com.del.app.enums.PortUploadType;
import com.del.app.utils.CommonUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortfolioDetails extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String portfolioNumber;
    String portfolioName;
    String fileName;
    String filePath;
    BigDecimal version;
    Date cutOffDate;
    Date executionDate;
    Long totalAccounts = 0L;
    Long noOfSuccessAccounts = 0L;
    Boolean isActive = Boolean.FALSE;
    @Enumerated(EnumType.STRING)
    PortUploadType uploadType;
    Long masterPortfolioId;

    public PortfolioDetails(String portfolioNumber, String portfolioName, String fileName, String filePath, BigDecimal version, Date cutOffDate, Date executionDate, Long totalAccounts, PortUploadType uploadType, Long masterPortfolioId) {
        this.portfolioNumber = portfolioNumber;
        this.portfolioName = portfolioName.toUpperCase();
        this.fileName = fileName;
        this.filePath = filePath;
        this.version = version;
        this.cutOffDate = cutOffDate;
        this.executionDate = executionDate;
        this.totalAccounts = totalAccounts;
        this.uploadType = uploadType;
        this.masterPortfolioId = masterPortfolioId;
    }
    public PortfolioDetails(String portfolioNumber, String portfolioName, String fileName, String filePath, BigDecimal version, Date cutOffDate, Date executionDate, Long totalAccounts, PortUploadType uploadType, Boolean isActive, Long masterPortfolioId) {
        this.portfolioNumber = portfolioNumber;
        this.portfolioName = portfolioName.toUpperCase();
        this.fileName = fileName;
        this.filePath = filePath;
        this.version = version;
        this.cutOffDate = cutOffDate;
        this.executionDate = executionDate;
        this.totalAccounts = totalAccounts;
        this.uploadType = uploadType;
        this.isActive = isActive;
        this.masterPortfolioId = masterPortfolioId;
    }
    public PortfolioDetails( String portfolioName, String fileName, String filePath, Long totalAccounts, PortUploadType uploadType) {
        this.portfolioName = portfolioName.toUpperCase();
        this.fileName = fileName;
        this.filePath = filePath;
        this.totalAccounts = totalAccounts;
        this.uploadType = uploadType;
    }

    public PortfolioDetailsDTO getPortfolioDetailsDTO() {
        return new PortfolioDetailsDTO(id, portfolioNumber, portfolioName, fileName, filePath, version, cutOffDate, executionDate, totalAccounts, isActive, creationDate, lastModifiedDate,
                CommonUtils.getUsername(createdBy), CommonUtils.getUsername(lastModifiedBy), masterPortfolioId);
    }
}