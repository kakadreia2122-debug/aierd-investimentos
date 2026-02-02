package com.aierd.investimentos.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CodeGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static String orderCode() {
        int suffix = 1000 + RANDOM.nextInt(9000);
        return "AIRD-" + LocalDate.now().format(FORMATTER) + "-" + suffix;
    }
}
