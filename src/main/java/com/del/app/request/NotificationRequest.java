package com.del.app.request;

import com.del.app.enums.NotificationCategory;
import com.del.app.enums.TemplateType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationRequest {
    Long userId;
    String newUsername;
    String createdByUsername;
    String roleName;
    NotificationCategory notificationCategory;
    String delLoanId;
    String delRequestNumber;
    TemplateType templateType;
    String fileName;
    String portfolioName;
    Long totalLoanAssigned;

    public NotificationRequest(Long userId, NotificationCategory notificationCategory, String createdByUsername, String fileName) {
        this.userId = userId;
        this.notificationCategory = notificationCategory;
        this.createdByUsername = createdByUsername;
        this.fileName = fileName;
    }

    public NotificationRequest(Long userId, String createdByUsername, NotificationCategory notificationCategory, String delLoanId, String newUsername) {
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.notificationCategory = notificationCategory;
        this.delLoanId = delLoanId;
        this.newUsername = newUsername;
    }

    public NotificationRequest(Long userId, String createdByUsername, String roleName, NotificationCategory notificationCategory, String delLoanId) {
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.roleName = roleName;
        this.notificationCategory = notificationCategory;
        this.delLoanId = delLoanId;
    }

    public NotificationRequest(Long userId, String newUsername, String createdByUsername, String roleName, NotificationCategory notificationCategory) {
        this.userId = userId;
        this.newUsername = newUsername;
        this.createdByUsername = createdByUsername;
        this.roleName = roleName;
        this.notificationCategory = notificationCategory;
    }

    public NotificationRequest(String delRequestNumber,Long userId, String createdByUsername, String roleName, NotificationCategory notificationCategory) {
        this.delRequestNumber = delRequestNumber;
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.roleName = roleName;
        this.notificationCategory = notificationCategory;
    }

    public NotificationRequest(Long userId, String createdByUsername, String newUsername, NotificationCategory notificationCategory) {
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.newUsername = newUsername;
        this.notificationCategory = notificationCategory;
    }

    public NotificationRequest(Long userId, String createdByUsername, String roleName, NotificationCategory notificationCategory, TemplateType templateType) {
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.roleName = roleName;
        this.notificationCategory = notificationCategory;
        this.templateType = templateType;
    }

    public NotificationRequest(Long userId, String createdByUsername, NotificationCategory notificationCategory) {
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.notificationCategory = notificationCategory;
    }

    public NotificationRequest(Long userId, String createdByUsername, NotificationCategory notificationCategory, String portfolioName, Long totalLoanAssigned) {
        this.userId = userId;
        this.createdByUsername = createdByUsername;
        this.notificationCategory = notificationCategory;
        this.portfolioName = portfolioName;
        this.totalLoanAssigned = totalLoanAssigned;
    }
}
