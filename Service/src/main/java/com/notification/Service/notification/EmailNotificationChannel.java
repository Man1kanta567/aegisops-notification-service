package com.notification.Service.notification;

import com.notification.Service.event.IncidentCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public  class EmailNotificationChannel implements  NotificationChannel{


    @Value("${spring.mail.recipient}")
    private String mailid;

    private final JavaMailSender mailSender;

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationChannel.class);

    public EmailNotificationChannel(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }



    public void sendEmailNotification(IncidentCreatedEvent eventDetails) {
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setTo(mailid);
        simpleMailMessage.setSubject("Incident Notification received ::"+eventDetails.incidentId());
        simpleMailMessage.setText("" +
                "Incident Id::"+eventDetails.incidentId() + "\n\n"+
                "Incident Type :"+eventDetails.type()+"\n\n"+
                "Incident source :"+eventDetails.source()+"\n\n"+
                "Incident severity :"+eventDetails.severity());


        mailSender.send(simpleMailMessage);
    }

    @Override
    public void sendNotification(IncidentCreatedEvent eventDetails) {
        logger.info("Email notification sending for incident ::"+eventDetails.incidentId());
        sendEmailNotification(eventDetails);
       logger.info("Email notification successfully sent");

    }

    @Override
    public NotificationType getType() {
        return NotificationType.EMAIL;
    }
}
