package com.del.app.repository;

import com.del.app.entity.NotificationTemplate;
import com.del.app.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, String> {
    Optional<NotificationTemplate> findByNameAndType(String name, NotificationType type);

    List<NotificationTemplate> findByNameInAndType(List<String> name, NotificationType type);

}
