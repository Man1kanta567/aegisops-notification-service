package com.notification.Service.notification;

import com.notification.Service.event.IncidentCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

@SpringBootTest
public class EmailNotificationChannelTest {


    @Autowired
    private EmailNotificationChannel emailChannel;



    @Test
    void shouldSendIncidentEmail() {

        System.out.println(
                "MAIL_USERNAME present: " +
                        (System.getenv("MAIL_USERNAME") != null)
        );

        System.out.println(
                "MAIL_APP_PASSWORD present: " +
                        (System.getenv("MAIL_APP_PASSWORD") != null)
        );
        IncidentCreatedEvent event = new IncidentCreatedEvent(
                java.util.UUID.randomUUID(),
                "INCIDENT_CREATED",
                "MONITORING",
                "CRITICAL"
        );

        emailChannel.sendNotification(event);
    }
}
