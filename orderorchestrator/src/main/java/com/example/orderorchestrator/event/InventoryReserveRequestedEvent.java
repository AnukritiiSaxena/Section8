package com.example.orderorchestrator.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryReserveRequestedEvent {
    private Long orderId;
}
