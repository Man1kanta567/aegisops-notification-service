
package com.notification.Service.delivery;

import com.notification.Service.notification.NotificationType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "notification_delivery",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_notification_delivery_incident_channel",
                        columnNames = {"incident_id", "channel"}
                )
        }
)
public class NotificationDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "incident_id", nullable = false)
    private UUID incidentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "last_error", length = 2000)
    private String lastError;

    protected NotificationDelivery() {
    }

    public NotificationDelivery(UUID incidentId, NotificationType channel) {
        this.incidentId = incidentId;
        this.channel = channel;
        this.status = DeliveryStatus.PENDING;
        this.attemptCount = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void recordAttempt(DeliveryStatus newStatus, String error) {
        this.attemptCount++;
        this.status = newStatus;
        this.lastError = error;
        this.updatedAt = Instant.now();
    }

    public DeliveryStatus getStatus() {
        return status;
    }
}
