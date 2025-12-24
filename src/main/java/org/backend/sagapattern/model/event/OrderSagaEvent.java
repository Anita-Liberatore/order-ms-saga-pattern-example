package org.backend.sagapattern.model.event;

import java.util.UUID;

public record OrderSagaEvent(
        UUID orderId,
        Integer customerId,
        Double amount,
        String status, // PENDING, SUCCESS, REJECTED
        String message
) {}
