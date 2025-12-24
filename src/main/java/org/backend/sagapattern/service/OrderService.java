package org.backend.sagapattern.service;

import org.backend.sagapattern.model.db.Order;
import org.backend.sagapattern.model.event.OrderSagaEvent;
import org.backend.sagapattern.model.request.OrderRequest;
import org.backend.sagapattern.model.response.OrderResponse;
import org.backend.sagapattern.repository.OrderRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.function.Consumer;

@Service
public class OrderService {
    private final StreamBridge streamBridge;
    private final OrderRepository orderRepository; // Usa JPA

    public OrderService(StreamBridge streamBridge, OrderRepository orderRepository) {
        this.streamBridge = streamBridge;
        this.orderRepository = orderRepository;
    }

    public OrderResponse createOrder(OrderRequest request) {
        UUID id = UUID.randomUUID();

        Order order = new Order(id, "PENDING", request.getCustomerId(), request.getAmount());
        orderRepository.save(order);

        OrderSagaEvent event = new OrderSagaEvent(id, request.getCustomerId(), request.getAmount(), "PENDING", "Order Pending");
        streamBridge.send("orderCreated-out-0", event);
        return OrderResponse.builder()
                .uuid(id).status("PENDING").build();
    }

    @Bean
    public Consumer<OrderSagaEvent> paymentResponseConsumer() {
        return event -> {
            orderRepository.findById(event.orderId()).ifPresent(order -> {
                order.setStatus(event.status().equals("SUCCESS") ? "CONFIRMED" : "CANCELLED");
                orderRepository.save(order);
            });
        };
    }
}
