package com.aierd.investimentos.service;

import com.aierd.investimentos.model.Order;
import com.aierd.investimentos.model.OrderItem;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.RoundingMode;

@Service
public class PagBankService {
    private final ObjectMapper objectMapper;
    private final String token;
    private final String env;
    private final String webhookUrl;

    public PagBankService(ObjectMapper objectMapper,
                          @Value("${PAGBANK_TOKEN:}") String token,
                          @Value("${PAGBANK_ENV:sandbox}") String env,
                          @Value("${PAGBANK_WEBHOOK_URL:}") String webhookUrl) {
        this.objectMapper = objectMapper;
        this.token = token;
        this.env = env;
        this.webhookUrl = webhookUrl;
    }

    public PagBankPixData createPixCharge(Order order) {
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Token PagBank nao configurado.");
        }

        String baseUrl = "sandbox".equalsIgnoreCase(env)
            ? "https://sandbox.api.pagseguro.com/orders"
            : "https://api.pagseguro.com/orders";

        Map<String, Object> payload = new HashMap<>();
        payload.put("reference_id", order.getCode());

        Map<String, Object> customer = new HashMap<>();
        customer.put("name", order.getCustomerName());
        customer.put("email", order.getCustomerEmail());

        String doc = onlyDigits(order.getCustomerDocument());
        if (doc.isBlank()) {
            throw new IllegalArgumentException("Informe CPF/CNPJ para pagamento PIX.");
        }
        customer.put("tax_id", doc);

        String phone = onlyDigits(order.getCustomerPhone());
        if (phone.length() >= 10) {
            Map<String, Object> phoneMap = new HashMap<>();
            phoneMap.put("country", "55");
            phoneMap.put("area", phone.substring(0, 2));
            phoneMap.put("number", phone.substring(2));
            phoneMap.put("type", "MOBILE");
            customer.put("phones", List.of(phoneMap));
        }

        payload.put("customer", customer);

        List<Map<String, Object>> items = order.getItems().stream().map(this::toItem).toList();
        payload.put("items", items);

        Map<String, Object> amount = new HashMap<>();
        amount.put("value", toCents(order.getTotalAmount()));
        Map<String, Object> qr = new HashMap<>();
        qr.put("amount", amount);

        OffsetDateTime expiresAt = order.getExpiresAt().atOffset(ZoneOffset.ofHours(-3));
        qr.put("expiration_date", expiresAt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        payload.put("qr_codes", List.of(qr));

        if (webhookUrl != null && !webhookUrl.isBlank()) {
            payload.put("notification_urls", List.of(webhookUrl));
        }

        try {
            String body = objectMapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Erro PagBank: " + response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String orderId = root.path("id").asText();
            JsonNode qrCode = root.path("qr_codes").isArray() && root.path("qr_codes").size() > 0
                ? root.path("qr_codes").get(0)
                : null;
            String qrText = qrCode != null ? qrCode.path("text").asText() : "";
            String qrImageUrl = "";
            String qrBase64 = "";

            if (qrCode != null && qrCode.path("links").isArray()) {
                for (JsonNode link : qrCode.path("links")) {
                    String rel = link.path("rel").asText();
                    String href = link.path("href").asText();
                    if ("QRCODE.PNG".equalsIgnoreCase(rel)) {
                        qrImageUrl = href;
                    }
                    if ("QRCODE.BASE64".equalsIgnoreCase(rel)) {
                        qrBase64 = href;
                    }
                }
            }

            return new PagBankPixData(orderId, qrText, qrImageUrl, qrBase64);
        } catch (Exception ex) {
            throw new IllegalStateException("Falha ao criar PIX PagBank: " + ex.getMessage(), ex);
        }
    }

    private Map<String, Object> toItem(OrderItem item) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", item.getProduct().getName());
        map.put("quantity", item.getQuantity());
        map.put("unit_amount", toCents(item.getUnitPrice()));
        return map;
    }

    private int toCents(BigDecimal value) {
        return value.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    private String onlyDigits(String value) {
        if (value == null) return "";
        return value.replaceAll("\\D", "");
    }
}
