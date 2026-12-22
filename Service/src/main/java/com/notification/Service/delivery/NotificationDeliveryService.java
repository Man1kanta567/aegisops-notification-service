package com.notification.Service.delivery;

import com.notification.Service.notification.NotificationType;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class NotificationDeliveryService {

    private final NotificationDeliveryRepository deliveryRepository;

    public NotificationDeliveryService(
            NotificationDeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    public NotificationDelivery createPendingDelivery(
            UUID incidentId,
            NotificationType channel) {

        NotificationDelivery delivery =
                new NotificationDelivery(incidentId, channel);

        return deliveryRepository.save(delivery);
    }

    public NotificationDelivery findOrCreateDelivery(
            UUID incidentId,
            NotificationType channel) {

        return deliveryRepository
                .findByIncidentIdAndChannel(incidentId, channel)
                .orElseGet(() -> createPendingDelivery(incidentId, channel));
    }


    public void updateDeliveryStatus(
            UUID incidentId,
            NotificationType channel,
            DeliveryStatus status,
            String error) {

        NotificationDelivery delivery = deliveryRepository
                .findByIncidentIdAndChannel(incidentId, channel)
                .orElseThrow(() -> new IllegalStateException(
                        "Delivery record not found for incident: " + incidentId
                ));

        delivery.recordAttempt(status, error);
        deliveryRepository.save(delivery);
    }
}