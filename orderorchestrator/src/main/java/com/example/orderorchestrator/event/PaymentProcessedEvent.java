package com.example.orderorchestrator.event;

public class PaymentProcessedEvent {
    private String orderId;
    private String paymentStatus;

    // Required getters and setters

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public boolean isPaymentSuccess() {
        return "SUCCESS".equalsIgnoreCase(paymentStatus);
    }
}
