package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.UserNotificationDTO;
import com.del.app.enums.NotificationCategory;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class UserNotification extends Auditable<String> {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    String description;
    Long userId;
    @Enumerated(EnumType.STRING)
    NotificationCategory notificationCategory;
    Boolean seen = Boolean.FALSE;


    public UserNotificationDTO getUserNotificationDTO(){
        return new UserNotificationDTO(id, description,userId,notificationCategory,creationDate,seen);
    }
}

