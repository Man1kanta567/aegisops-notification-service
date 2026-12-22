package com.notification.Service.delivery;

import com.notification.Service.notification.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, UUID> {

    boolean existsByIncidentIdAndChannel(
            UUID incidentId,
            NotificationType channel
    );

    Optional<NotificationDelivery> findByIncidentIdAndChannel(
            UUID incidentId,
            NotificationType channel
    );

}
