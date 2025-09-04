package com.example.orderorchestrator.listener;

import com.example.orderorchestrator.event.OrderCancelledEvent;
import com.example.orderorchestrator.service.OrderOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCancelledEventListener {

    private final OrderOrchestratorService orchestratorService;

    @KafkaListener(topics = "order-cancelled", groupId = "order-orchestrator")
    public void handleOrderCancelled(OrderCancelledEvent event) {
        Long orderId = event.getOrderId();
        System.out.println("🛑 Received OrderCancelledEvent for orderId: " + orderId + ", reason: " + event.getReason());

        boolean updated = orchestratorService.updateSagaState(orderId, "Cancelled");
        if (updated) {
            System.out.println("💾 Saga state updated to Cancelled for orderId: " + orderId);
        } else {
            System.out.println("❌ Failed to update saga state to Cancelled for orderId: " + orderId);
        }

        // Optionally notify user service, refund service, etc.
    }
}
