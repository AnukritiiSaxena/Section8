package com.example.orderorchestrator.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "saga_state")
public class SagaState {
    @Id
    private String id;
    private Long orderId;
    private String status;
}
