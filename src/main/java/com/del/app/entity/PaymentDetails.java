package com.del.app.entity;

import com.del.app.audit.Auditable;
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
public class PaymentDetails extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String fileName;
    String filePath;
    Long totalAccounts;
    Long noOfSuccessRecords =0L;
    Long templateId;
    @Enumerated(EnumType.STRING)
    JobStatus jobStatus = JobStatus.INPROGRESS;
    Long noOfErrorAccounts = 0L;
    Long noOfDuplicateAccounts = 0L;
    Long noOfSuspenseRecords = 0L;
    String portfolioName;
    String bankId;

    public PaymentDetails(String fileName, String filePath, Long totalAccounts, Long templateId) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.totalAccounts = totalAccounts;
        this.templateId = templateId;
    }

    public PaymentDetails(String fileName, String filePath, Long totalAccounts, Long templateId,String portfolioName) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.totalAccounts = totalAccounts;
        this.templateId = templateId;
        this.portfolioName = portfolioName;
    }
    public PaymentDetails(String fileName, String filePath, Long totalAccounts, Long templateId,String portfolioName,String bankId) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.totalAccounts = totalAccounts;
        this.templateId = templateId;
        this.portfolioName = portfolioName;
        this.bankId = bankId;
    }
}
