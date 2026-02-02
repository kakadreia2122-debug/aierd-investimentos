package com.aierd.investimentos.repository;

import com.aierd.investimentos.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByCode(String code);

    Optional<Order> findByPagbankOrderId(String pagbankOrderId);
}
