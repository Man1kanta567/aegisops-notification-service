package com.notification.Service.consumer;

import com.notification.Service.event.IncidentCreatedEvent;
import com.notification.Service.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class IncidentEventConsumer {

    private final NotificationService service;

    public IncidentEventConsumer(NotificationService service) {
        this.service = service;
    }

    @KafkaListener(topics = "incident-events", groupId = "notification-service-group")
    public void consumeEvent(IncidentCreatedEvent event) {
        service.receiveEventDetails(event);
    }


}
