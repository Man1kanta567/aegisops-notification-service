
package com.notification.Service.notification;

import com.notification.Service.delivery.DeliveryStatus;
import com.notification.Service.delivery.NotificationDelivery;
import com.notification.Service.delivery.NotificationDeliveryService;
import com.notification.Service.event.IncidentCreatedEvent;
import com.notification.Service.exception.NotificationDeliveryException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

@Component
public class NotificationRouter {

    private static final Logger logger =
            LoggerFactory.getLogger(NotificationRouter.class);

    private final List<NotificationChannel> notificationChannels;
    private final NotificationDeliveryService deliveryService;

    public NotificationRouter(
            List<NotificationChannel> notificationChannels,
            NotificationDeliveryService deliveryService) {

        this.notificationChannels = notificationChannels;
        this.deliveryService = deliveryService;
    }

    private final Map<String, EnumSet<NotificationType>> routingPolicy =
            Map.of(
                    "CRITICAL", EnumSet.allOf(NotificationType.class),
                    "HIGH", EnumSet.of(
                            NotificationType.EMAIL,
                            NotificationType.PUSH
                    ),
                    "MEDIUM", EnumSet.of(NotificationType.EMAIL),
                    "LOW", EnumSet.noneOf(NotificationType.class)
            );

    public void sendNotification(IncidentCreatedEvent eventDetails) {

        if (eventDetails == null || eventDetails.severity() == null) {
            throw new IllegalArgumentException(
                    "Incident event and severity must not be null"
            );
        }

        EnumSet<NotificationType> channelTypes =
                routingPolicy.get(eventDetails.severity());

        if (channelTypes == null) {
            throw new IllegalArgumentException(
                    "Unsupported severity: " + eventDetails.severity()
            );
        }

        NotificationDeliveryException firstFailure = null;

        for (NotificationChannel channel : notificationChannels) {

            if (!channelTypes.contains(channel.getType())) {
                continue;
            }

            try {
                NotificationDelivery delivery =
                        deliveryService.findOrCreateDelivery(
                                eventDetails.incidentId(),
                                channel.getType()
                        );

                if (isAlreadyProcessed(delivery.getStatus())) {
                    logger.info(
                            "Skipping already processed notification. " +
                                    "Incident: {}, Channel: {}",
                            eventDetails.incidentId(),
                            channel.getType()
                    );
                    continue;
                }

                try {
                    sendToChannel(channel, eventDetails);

                    DeliveryStatus finalStatus =
                            (channel.getType().equals(NotificationType.SMS)
                                    || channel.getType().equals(NotificationType.PUSH))
                                    ? DeliveryStatus.SIMULATED
                                    : DeliveryStatus.SENT;
                    deliveryService.updateDeliveryStatus(
                            eventDetails.incidentId(),
                            channel.getType(),
                            finalStatus,
                            null
                    );

                } catch (Exception exception) {

                    try {
                        deliveryService.updateDeliveryStatus(
                                eventDetails.incidentId(),
                                channel.getType(),
                                DeliveryStatus.FAILED,
                                exception.getMessage()
                        );
                    } catch (Exception databaseException) {
                        exception.addSuppressed(databaseException);

                        logger.error(
                                "Could not persist failure status. Incident: {}, Channel: {}",
                                eventDetails.incidentId(),
                                channel.getType(),
                                databaseException
                        );
                    }

                    throw exception;
                }

            } catch (Exception exception) {

                logger.error(
                        "Failed to process notification through channel: {}",
                        channel.getType(),
                        exception
                );

                if (firstFailure == null) {
                    firstFailure = new NotificationDeliveryException(
                            "One or more notification channels failed"
                    );
                }

                firstFailure.addSuppressed(
                        new NotificationDeliveryException(
                                "Delivery failed for channel: "
                                        + channel.getType(),
                                exception
                        )
                );
            }
        }

        if (firstFailure != null) {
            throw firstFailure;
        }
    }

    private void sendToChannel(
            NotificationChannel notificationChannel,
            IncidentCreatedEvent event) {

        logger.info(
                "Sending notification via {} for incident {}",
                notificationChannel.getType(),
                event.incidentId()
        );

        notificationChannel.sendNotification(event);
    }

    private boolean isAlreadyProcessed(DeliveryStatus status) {
        return status == DeliveryStatus.SENT
                || status == DeliveryStatus.DELIVERED
                || status == DeliveryStatus.SIMULATED;
    }
}
