package com.pmpml.pmpml_smartpass;

import java.time.LocalDateTime;

public record BusPassApplicationResponse(
        Long applicationId,
        String status,
        LocalDateTime applicationDate,
        String message) {

    public static BusPassApplicationResponse from(
            BusPassApplication application) {
        return new BusPassApplicationResponse(
                application.getApplicationId(),
                application.getStatus(),
                application.getApplicationDate(),
                "Your application has been submitted successfully!");
    }
}
