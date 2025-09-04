package com.example.orderorchestrator.listener;

import com.example.orderorchestrator.event.InventoryReserveResponseEvent;
import com.example.orderorchestrator.event.OrderCancelledEvent;
import com.example.orderorchestrator.service.OrderOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReserveResponseEventListener {

    private final OrderOrchestratorService orchestratorService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "inventory-reserve-responded", groupId = "order-orchestrator")
    public void handleInventoryReserveResponse(InventoryReserveResponseEvent event) {
        Long orderId = event.getOrderId();
        System.out.println("📦 Received InventoryReserveResponseEvent: " + event);

        if (event.isReserveSuccess()) {
            boolean updated = orchestratorService.updateSagaState(orderId, "InventoryReserved");
            if (updated) {
                System.out.println("✅ Inventory reserved for orderId: " + orderId);
            } else {
                System.out.println("❌ Failed to update saga state for orderId: " + orderId);
            }

            // 🔄 Optionally send next step in saga (e.g. ShippingRequestedEvent)
        } else {
            boolean updated = orchestratorService.updateSagaState(orderId, "Cancelled");
            if (updated) {
                System.out.println("❌ Inventory reservation failed, saga cancelled for orderId: " + orderId);
            } else {
                System.out.println("❌ Failed to update saga state for failed inventory reservation, orderId: " + orderId);
            }

            OrderCancelledEvent cancelledEvent = new OrderCancelledEvent(orderId, event.getReason());
            kafkaTemplate.send("order-cancelled", cancelledEvent);
        }
    }
}
