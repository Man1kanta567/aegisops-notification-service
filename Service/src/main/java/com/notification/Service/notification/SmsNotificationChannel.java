
package com.notification.Service.notification;

import com.notification.Service.event.IncidentCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationChannel implements NotificationChannel {

    private static final Logger logger =
            LoggerFactory.getLogger(SmsNotificationChannel.class);

    @Override
    public NotificationType getType() {
        return NotificationType.SMS;
    }

    @Override
    public void sendNotification(IncidentCreatedEvent eventDetails) {
        sendSMSNotification(eventDetails);
    }

    public void sendSMSNotification(IncidentCreatedEvent eventDetails) {
        String message = String.format(
                "AEGIS-Ops Alert: %s incident detected. Incident ID: %s. Source: %s",
                eventDetails.severity(),
                eventDetails.incidentId(),
                eventDetails.source()
        );

        logger.info(
                "[MOCK SMS] Delivery simulated. Incident ID: {}, Message: {}",
                eventDetails.incidentId(),
                message
        );
    }
}
