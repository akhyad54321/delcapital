package com.del.app.dto;

import com.del.app.enums.NotificationCategory;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserNotificationDTO {
    String id;
    String description;
    Long userId;
    NotificationCategory notificationCategory;
    Date creationDate;
    Boolean seen;
}
