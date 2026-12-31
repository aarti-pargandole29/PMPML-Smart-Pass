package com.pmpml.pmpml_smartpass;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PassengerApplicationResponse(
        Long applicationId,
        String category,
        String fromStop,
        String toStop,
        String duration,
        LocalDateTime applicationDate,
        String status,
        BigDecimal feeAmount) {

    public PassengerApplicationResponse {
        if (status != null
                && status.equalsIgnoreCase("Pending Verification")) {
            status = "Pending";
        }
    }
}
