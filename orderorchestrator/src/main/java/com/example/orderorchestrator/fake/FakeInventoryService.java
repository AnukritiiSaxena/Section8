package com.example.orderorchestrator.fake;

import com.example.orderorchestrator.event.InventoryReserveRequestedEvent;
import com.example.orderorchestrator.event.InventoryReserveResponseEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FakeInventoryService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "inventory-reserve-requested", groupId = "fake-inventory-service")
    public void handleInventoryRequest(InventoryReserveRequestedEvent event) {
        Long orderId = event.getOrderId();
        System.out.println("📥 [FakeInventoryService] Received InventoryReserveRequestedEvent for orderId: " + orderId);

        // Simulate inventory reservation success (set to false to simulate failure)
        boolean reserveSuccess = true;
        String reason = "";

        InventoryReserveResponseEvent responseEvent = new InventoryReserveResponseEvent(
                orderId,
                reserveSuccess,
                reason
        );

        // Send response event back to orchestrator
        kafkaTemplate.send("inventory-reserve-responded", responseEvent);
        System.out.println("📤 [FakeInventoryService] Sent InventoryReserveResponseEvent: " + responseEvent);
    }
}

