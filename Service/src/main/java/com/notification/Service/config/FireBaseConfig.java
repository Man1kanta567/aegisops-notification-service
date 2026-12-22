package com.notification.Service.config;


import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class FireBaseConfig {


    public FirebaseApp firebaseApp() throws IOException {


        if(!FirebaseApp.getApps().isEmpty())
        {
            return FirebaseApp.getInstance();
        }
        GoogleCredentials credentials = GoogleCredentials.getApplicationDefault();
        FirebaseOptions options = FirebaseOptions.builder().setCredentials(credentials).build();
        return FirebaseApp.initializeApp(options);
    }
}
