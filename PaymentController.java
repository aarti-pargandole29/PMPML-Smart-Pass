package com.pmpml.pmpml_smartpass;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final SessionSecurity sessionSecurity;

    public PaymentController(
            PaymentService paymentService,
            SessionSecurity sessionSecurity) {
        this.paymentService = paymentService;
        this.sessionSecurity = sessionSecurity;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse submitReference(
            @RequestBody PaymentReferenceRequest request,
            @RequestHeader(name = "X-CSRF-TOKEN", required = false)
            String csrfToken,
            HttpServletRequest servletRequest) {
        sessionSecurity.requireValidCsrfToken(servletRequest, csrfToken);
        long accountId = sessionSecurity.requireAccountId(servletRequest);
        return paymentService.submitReference(accountId, request);
    }

    @PostMapping("/{paymentId}/verify")
    public PaymentResponse verifyPayment(
            @PathVariable long paymentId,
            @RequestHeader(name = "X-CSRF-TOKEN", required = false)
            String csrfToken,
            HttpServletRequest request) {
        sessionSecurity.requireValidCsrfToken(request, csrfToken);
        long adminAccountId = sessionSecurity.requireAccountId(request);
        return paymentService.verifyPayment(adminAccountId, paymentId);
    }

    @GetMapping("/applications/{applicationId}")
    public PaymentResponse getPayment(
            @PathVariable long applicationId,
            HttpServletRequest request) {
        long accountId = sessionSecurity.requireAccountId(request);
        return paymentService.getPayment(accountId, applicationId);
    }
}
