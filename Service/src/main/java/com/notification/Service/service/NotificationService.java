package com.notification.Service.service;

import com.notification.Service.consumer.IncidentEventConsumer;
import com.notification.Service.event.IncidentCreatedEvent;
import com.notification.Service.notification.EmailNotificationChannel;
import com.notification.Service.notification.NotificationChannel;
import com.notification.Service.notification.NotificationRouter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRouter notificationRouter;

    public NotificationService(NotificationRouter notificationRouter) {
        this.notificationRouter = notificationRouter;
    }


    public void receiveEventDetails(IncidentCreatedEvent event) {
            logger.info("received event with details ::" + event);
            handleExceptions(event);
            if (event.severity().equals("CRITICAL")) {
                logger.info(" Urgent  notification received: critical event received with the details :::" + event);
            } else if (event.severity().equals("HIGH")) {
                logger.info(" High priority notification received with details :: " + event);
            } else if (event.severity().equals("MEDIUM")) {
               logger.info("Standard notificatio received with details ::" + event);
            } else if (event.severity().equals("LOW")) {
                logger.info("low priority notifcation received with details ::" + event);
            }
               notificationRouter.sendNotification(event);
            logger.info("email notification sent with event details ...");
        }


    private  void  handleExceptions(IncidentCreatedEvent event)  {
        if (event == null) {
            throw new IllegalArgumentException("event received is null");
        }
        if (event.severity() == null) {
            throw new IllegalArgumentException("there is no severity in the incident received");
        }
        if (!(event.severity().equals("CRITICAL") || event.severity().equals("HIGH") || event.severity().equals("MEDIUM") || event.severity().equals("LOW"))) {
            throw new IllegalArgumentException(" invalid event with severity received with ::" + event.severity());
        }
    }
}
