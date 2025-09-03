package com.example.orderorchestrator.listener;

import com.example.orderorchestrator.event.InventoryReserveRequestedEvent;
import com.example.orderorchestrator.event.OrderCancelledEvent;
import com.example.orderorchestrator.event.PaymentProcessedEvent;
import com.example.orderorchestrator.service.OrderOrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentProcessedEventListener {

    private final OrderOrchestratorService orchestratorService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "payment-processed", groupId = "order-orchestrator")
    public void handlePaymentProcessed(PaymentProcessedEvent event) {
        System.out.println("🔥 Received PaymentProcessedEvent: " + event);

        Long orderId;
        try {
            orderId = Long.valueOf(event.getOrderId());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid orderId format: " + event.getOrderId());
            return;
        }

        if (event.isPaymentSuccess()) {
            System.out.println("✅ Payment success for orderId: " + orderId);
            boolean updated = orchestratorService.updateSagaState(orderId, "PaymentSuccess");
            if (updated) {
                System.out.println("💾 Saga state updated to PaymentSuccess for orderId: " + orderId);
            } else {
                System.out.println("❌ Failed to update saga state for orderId: " + orderId);
            }

            InventoryReserveRequestedEvent inventoryEvent = new InventoryReserveRequestedEvent(orderId);
            kafkaTemplate.send("inventory-reserve-requested", inventoryEvent);

        } else {
            System.out.println("❌ Payment failed for orderId: " + orderId);
            boolean updated = orchestratorService.updateSagaState(orderId, "Cancelled");
            if (updated) {
                System.out.println("💾 Saga state updated to Cancelled for orderId: " + orderId);
            } else {
                System.out.println("❌ Failed to update saga state for orderId: " + orderId);
            }

            OrderCancelledEvent cancelledEvent = new OrderCancelledEvent(orderId, "Payment Failed");
            kafkaTemplate.send("order-cancelled", cancelledEvent);
        }
    }
}
