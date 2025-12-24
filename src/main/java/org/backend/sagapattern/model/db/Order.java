package org.backend.sagapattern.model.db;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    private UUID id;
    private Double amount;
    private Integer customerId;
    private String status;

    public Order(UUID id, String status, Integer customerId, Double amount) {
        this.id = id;
        this.status = status;
        this.customerId = customerId;
        this.amount = amount;
    }

    public Order() {

    }
}
