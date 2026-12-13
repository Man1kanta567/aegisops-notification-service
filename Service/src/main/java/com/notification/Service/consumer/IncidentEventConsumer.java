package com.notification.Service.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class IncidentEventConsumer {

    @KafkaListener(topics = "incident-events",groupId = "notification-service-group")
    public  void consumeEvent(String message)
    {
        System.out.println("received event from producer with message :"+message);
    }

}
