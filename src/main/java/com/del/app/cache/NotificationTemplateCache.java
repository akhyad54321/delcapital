package com.del.app.cache;

import com.del.app.entity.NotificationTemplate;
import com.del.app.enums.NotificationType;
import com.del.app.repository.NotificationTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.del.app.constants.LoanMsgConstants.NOC_TEMPLATE;
import static com.del.app.constants.LoanMsgConstants.SETTLEMENT_OFFER_TEMPLATE;

@Configuration
@Order(1)
public class NotificationTemplateCache {
    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Bean
    public Map<String, String> getNotificationTemplate() {
        List<NotificationTemplate> settlementNotificationTemplate = notificationTemplateRepository.findByNameInAndType(new ArrayList<>(List.of(SETTLEMENT_OFFER_TEMPLATE,NOC_TEMPLATE)), NotificationType.EMAIL);
        return settlementNotificationTemplate.stream().collect(Collectors.toMap(NotificationTemplate::getName,NotificationTemplate::getContent));
    }
}
