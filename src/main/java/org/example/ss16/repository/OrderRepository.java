package org.example.ss16.repository;

import org.example.ss16.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("select coalesce(sum(o.totalAmount), 0) from Order o")
    BigDecimal calculateTotalRevenue();
}
