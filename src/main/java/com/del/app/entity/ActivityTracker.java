package com.del.app.entity;

import com.del.app.dto.ActivityTrackerDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

import static javax.persistence.TemporalType.TIMESTAMP;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class ActivityTracker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String activityName;
    String comment;
    Long userId;
    String delLoanId;
    String genericId; //This can be ID of any Table depend on the Activity / Comments
    Long creatorId;
    String creatorRole;
    String createdBy;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ActivityTrackerAttachments> activityTrackerAttachments;
    @Temporal(TIMESTAMP)
    Date creationDate = new Date();

    public ActivityTracker(ActivityTrackerDTO activityTrackerDTO) {
        super();
        this.activityName = activityTrackerDTO.getActivityName();
        this.comment = activityTrackerDTO.getComment();
        this.userId = activityTrackerDTO.getUserId();
        this.delLoanId = activityTrackerDTO.getDelLoanId();
        this.genericId = activityTrackerDTO.getGenericId();
        this.creatorId = activityTrackerDTO.getCreatorId();
        this.creatorRole = activityTrackerDTO.getCreatorRole();
        this.createdBy = activityTrackerDTO.getCreatedBy();
        this.activityTrackerAttachments = activityTrackerDTO.getActivityTrackerAttachmentsList();
    }
}
