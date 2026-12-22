package com.notification.Service.notification;

import com.notification.Service.event.IncidentCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PushNotificationChannel implements NotificationChannel {

    private static final Logger logger =
            LoggerFactory.getLogger(PushNotificationChannel.class);

    @Override
    public NotificationType getType() {
        return NotificationType.PUSH;
    }

    @Override
    public void sendNotification(IncidentCreatedEvent event) {
        logger.info(
                "[MOCK PUSH] Incident: {}, Severity: {}",
                event.incidentId(),
                event.severity()
        );
    }
}