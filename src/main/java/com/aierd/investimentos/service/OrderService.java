package com.aierd.investimentos.service;

import com.aierd.investimentos.dto.CheckoutItemRequest;
import com.aierd.investimentos.model.*;
import com.aierd.investimentos.repository.OrderRepository;
import com.aierd.investimentos.repository.ProductRepository;
import com.aierd.investimentos.util.CodeGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final int expirationMinutes;
    private final PagBankService pagBankService;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        PagBankService pagBankService,
                        @Value("${app.payment.expiration-minutes:30}") int expirationMinutes) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.pagBankService = pagBankService;
        this.expirationMinutes = expirationMinutes;
    }

    public Order createOrder(User user,
                             PaymentMethod paymentMethod,
                             List<CheckoutItemRequest> items,
                             String customerName,
                             String customerEmail,
                             String customerDocument,
                             String customerPhone) {
        Order order = new Order();
        order.setCode(CodeGenerator.orderCode());
        order.setStatus(OrderStatus.PENDENTE);
        order.setPaymentMethod(paymentMethod);
        order.setCreatedAt(LocalDateTime.now());
        order.setExpiresAt(LocalDateTime.now().plusMinutes(expirationMinutes));
        order.setUser(user);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setCustomerDocument(customerDocument);
        order.setCustomerPhone(customerPhone);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CheckoutItemRequest itemRequest : items) {
            Product product = productRepository.findById(itemRequest.getProductId()).orElseThrow();
            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setTotalPrice(lineTotal);

            orderItems.add(item);
            total = total.add(lineTotal);
        }

        order.setTotalAmount(total);
        order.setItems(orderItems);

        Order saved = orderRepository.save(order);

        if (paymentMethod == PaymentMethod.PIX) {
            PagBankPixData pixData = pagBankService.createPixCharge(saved);
            saved.setPagbankOrderId(pixData.orderId());
            saved.setPixQrText(pixData.qrText());
            saved.setPixQrImageUrl(pixData.qrImageUrl());
            saved.setPixQrBase64(pixData.qrBase64());
            saved = orderRepository.save(saved);
        }

        return saved;
    }
}
