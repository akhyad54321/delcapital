package com.del.app.response;

import com.del.app.entity.ActivityTrackerAttachments;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ActivityTrackerResponse {

    String activityName;
    Date creationDate;
    String comment;
    List<ActivityTrackerAttachments> activityTrackerAttachmentsList;
    String creatorBy;

    public ActivityTrackerResponse(String activityName, Date creationDate) {
        this.activityName = activityName;
        this.creationDate = creationDate;
    }
}
