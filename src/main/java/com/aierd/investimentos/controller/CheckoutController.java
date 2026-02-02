package com.aierd.investimentos.controller;

import com.aierd.investimentos.dto.CheckoutRequest;
import com.aierd.investimentos.model.Order;
import com.aierd.investimentos.model.User;
import com.aierd.investimentos.repository.UserRepository;
import com.aierd.investimentos.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class CheckoutController {
    private final OrderService orderService;
    private final UserRepository userRepository;

    public CheckoutController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@Valid @RequestBody CheckoutRequest request, HttpSession session) {
        try {
            User user = null;
            Object userId = session.getAttribute(AuthController.USER_SESSION_KEY);
            if (userId != null) {
                user = userRepository.findById((Long) userId).orElse(null);
            }
            Order order = orderService.createOrder(
                user,
                request.getPaymentMethod(),
                request.getItems(),
                request.getCustomerName(),
                request.getCustomerEmail(),
                request.getCustomerDocument(),
                request.getCustomerPhone()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("orderCode", order.getCode());
            response.put("totalAmount", order.getTotalAmount());
            response.put("expiresAt", order.getExpiresAt());
            response.put("paymentMethod", order.getPaymentMethod());
            response.put("pixQrText", order.getPixQrText());
            response.put("pixQrImageUrl", order.getPixQrImageUrl());
            response.put("pixQrBase64", order.getPixQrBase64());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Nao foi possivel finalizar o pedido.");
            error.put("detail", ex.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
