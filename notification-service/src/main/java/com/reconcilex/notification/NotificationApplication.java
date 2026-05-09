package com.reconcilex.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@SpringBootApplication
public class NotificationApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }

    @Service
    public static class NotificationListener {

        @KafkaListener(topics = "RECONCILIATION_COMPLETED", groupId = "notification-group")
        public void listenReconciliation(String message) {
            System.out.println("🔔 [NOTIFICATION] Reconciliation completed: " + message);
        }

        @KafkaListener(topics = "PAYMENT_FAILED", groupId = "notification-group")
        public void listenPaymentFailed(String message) {
            System.out.println("🚨 [NOTIFICATION] Payment failed: " + message);
        }
    }
}
