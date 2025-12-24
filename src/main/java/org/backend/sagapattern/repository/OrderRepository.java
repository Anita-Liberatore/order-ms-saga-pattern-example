package org.backend.sagapattern.repository;

import org.backend.sagapattern.model.db.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> { }
