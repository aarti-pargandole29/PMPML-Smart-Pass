package com.pmpml.pmpml_smartpass;

public record AuthStatusResponse(
        boolean authenticated,
        boolean registered,
        String fullName,
        String email,
        String mobile,
        String csrfToken) {
}
