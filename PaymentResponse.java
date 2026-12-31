package com.pmpml.pmpml_smartpass;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long paymentId,
        Long applicationId,
        BigDecimal feeAmount,
        String transactionReference,
        String status,
        LocalDateTime createdAt) {

    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getApplication().getApplicationId(),
                payment.getFeeAmount(),
                payment.getTransactionReference(),
                payment.getStatus(),
                payment.getCreatedAt());
    }
}
