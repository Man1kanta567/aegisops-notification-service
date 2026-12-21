package com.notification.Service.event;

import org.apache.kafka.shaded.com.google.protobuf.DescriptorProtos;

import java.util.UUID;

public record IncidentCreatedEvent(
        UUID incidentId,
        String type,
        String source,
        String severity
) {
}
