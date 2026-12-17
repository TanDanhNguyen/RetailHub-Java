package com.retailhub.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "com.retailhub.notification",
                "com.retailhub.application",
                "com.retailhub.infrastructure"
        }
)
public class NotificationWorkerApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                NotificationWorkerApplication.class,
                args
        );
    }
}