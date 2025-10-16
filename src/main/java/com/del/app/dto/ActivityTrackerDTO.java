package com.del.app.dto;

import com.del.app.entity.ActivityTrackerAttachments;
import com.del.app.response.TokenResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Temporal;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

import static javax.persistence.TemporalType.TIMESTAMP;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActivityTrackerDTO implements Serializable {
    Long id;
    String activityName;
    String comment;
    Long userId;
    String delLoanId;
    String genericId;
    Long creatorId;
    String creatorRole;
    String createdBy;
    List<ActivityTrackerAttachments> activityTrackerAttachmentsList;
    @Temporal(TIMESTAMP) Date creationDate;

    public ActivityTrackerDTO(String activityName, String comment, Long userId, TokenResponse tokenResponse) {
        super();
        this.activityName = activityName;
        this.comment = comment;
        this.userId = userId;
        this.creatorId = tokenResponse.getUserId();
        this.creatorRole = tokenResponse.getAuthority();
        this.createdBy = tokenResponse.getEmail();
    }
    public ActivityTrackerDTO(String activityName, String comment,  TokenResponse tokenResponse) {
        super();
        this.activityName = activityName;
        this.comment = comment;
        this.creatorId = tokenResponse.getUserId();
        this.creatorRole = tokenResponse.getAuthority();
        this.createdBy = tokenResponse.getEmail();
    }


    public ActivityTrackerDTO(String activityName, String comment, String delLoanId, TokenResponse tokenResponse) {
        super();
        this.activityName = activityName;
        this.comment = comment;
        this.delLoanId = delLoanId;
        this.creatorId = tokenResponse.getUserId();
        this.creatorRole = tokenResponse.getAuthority();
        this.createdBy = tokenResponse.getEmail();
    }

    public ActivityTrackerDTO(String activityName, String comment, TokenResponse tokenResponse, String genericId) {
        super();
        this.activityName = activityName;
        this.comment = comment;
        this.genericId = genericId;
        this.creatorId = tokenResponse.getUserId();
        this.creatorRole = tokenResponse.getAuthority();
        this.createdBy = tokenResponse.getEmail();
    }

    public ActivityTrackerDTO(String activityName, String comment, String delLoanId, TokenResponse tokenResponse, List<ActivityTrackerAttachments> activityTrackerAttachmentsList) {
        super();
        this.activityName = activityName;
        this.comment = comment;
        this.delLoanId = delLoanId;
        this.creatorId = tokenResponse.getUserId();
        this.creatorRole = tokenResponse.getAuthority();
        this.activityTrackerAttachmentsList = activityTrackerAttachmentsList;
        this.createdBy = tokenResponse.getEmail();
    }
}
