package com.example.orderorchestrator.service;

import com.example.orderorchestrator.model.SagaState;
import com.example.orderorchestrator.repository.SagaStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderOrchestratorService {

    private final SagaStateRepository sagaStateRepository;

    public boolean updateSagaState(Long orderId, String status) {
        try {
            SagaState sagaState = sagaStateRepository.findByOrderId(orderId)
                    .orElseGet(() -> {
                        SagaState newState = new SagaState();
                        newState.setOrderId(orderId);
                        return newState;
                    });
            sagaState.setStatus(status);

            sagaStateRepository.save(sagaState);
            return true;
        } catch (Exception e) {
            // Log error here if you want
            return false;
        }
    }

}
