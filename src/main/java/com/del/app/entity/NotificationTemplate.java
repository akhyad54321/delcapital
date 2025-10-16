package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.NotificationTemplateDTO;
import com.del.app.enums.NotificationType;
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
public class NotificationTemplate extends Auditable<String> {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique=true)
    String id;
    String name;

    @Enumerated(EnumType.STRING)
    NotificationType type;
    String title;
    @Column(columnDefinition = "TEXT")
    String content;

    public NotificationTemplateDTO getNotificationTemplateDTO(){
        return new NotificationTemplateDTO(name, type, title, content);
    }

}
