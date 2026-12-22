package com.notification.Service.notification;

import com.notification.Service.event.IncidentCreatedEvent;

public interface NotificationChannel {

   void sendNotification(IncidentCreatedEvent eventDetails) ;

   NotificationType getType();

}
