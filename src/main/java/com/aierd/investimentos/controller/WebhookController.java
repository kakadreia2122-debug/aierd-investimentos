package com.aierd.investimentos.controller;

import com.aierd.investimentos.model.Order;
import com.aierd.investimentos.model.OrderStatus;
import com.aierd.investimentos.repository.OrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class WebhookController {
    private final OrderRepository orderRepository;

    public WebhookController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @PostMapping("/webhook/pagbank")
    public ResponseEntity<String> pagbankWebhook(@RequestBody JsonNode payload) {
        String referenceId = payload.path("reference_id").asText();
        String pagbankOrderId = payload.path("id").asText();

        Optional<Order> orderOpt = referenceId == null || referenceId.isBlank()
            ? orderRepository.findByPagbankOrderId(pagbankOrderId)
            : orderRepository.findByCode(referenceId);

        if (orderOpt.isEmpty()) {
            return ResponseEntity.ok("ignored");
        }

        Order order = orderOpt.get();
        String status = payload.path("charges").isArray() && payload.path("charges").size() > 0
            ? payload.path("charges").get(0).path("status").asText()
            : "";

        if ("PAID".equalsIgnoreCase(status)) {
            order.setStatus(OrderStatus.PAGO);
            orderRepository.save(order);
        }
        if ("CANCELED".equalsIgnoreCase(status)) {
            order.setStatus(OrderStatus.CANCELADO);
            orderRepository.save(order);
        }

        return ResponseEntity.ok("ok");
    }
}
