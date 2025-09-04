package com.example.orderorchestrator.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryReserveResponseEvent {
    private Long orderId;
    private boolean reserveSuccess;
    private String reason; // e.g. "Out of stock"
}
