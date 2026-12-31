package com.pmpml.pmpml_smartpass;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {

    private static final int MAX_REFERENCE_LENGTH = 128;

    private final PaymentRepository paymentRepository;
    private final BusPassApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            BusPassApplicationRepository applicationRepository,
            UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PaymentResponse submitReference(
            long accountId,
            PaymentReferenceRequest request) {
        if (request == null || request.getApplicationId() == null
                || request.getApplicationId() <= 0) {
            throw badRequest("A valid application ID is required.");
        }

        String reference = validateReference(request.getTransactionReference());
        BusPassApplication application = findPassengerApplication(
                request.getApplicationId(), accountId);
        if (paymentRepository.existsByApplication_ApplicationId(
                application.getApplicationId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A payment reference has already been submitted for this application.");
        }
        if (application.getFeeAmount() == null
                || application.getFeeAmount().signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This application does not have a valid saved fee.");
        }

        Payment payment = new Payment();
        payment.setApplication(application);
        payment.setFeeAmount(application.getFeeAmount());
        payment.setTransactionReference(reference);
        payment.setStatus("PENDING");

        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(long accountId, long applicationId) {
        BusPassApplication application =
                findPassengerApplication(applicationId, accountId);
        Payment payment = paymentRepository
                .findByApplication_ApplicationId(application.getApplicationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No payment reference has been submitted for this application."));
        return PaymentResponse.from(payment);
    }

    @Transactional
    public PaymentResponse verifyPayment(long adminAccountId, long paymentId) {
        User admin = userRepository.findByAccountAccountId(adminAccountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Administrator access is required."));
        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Administrator access is required.");
        }

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found."));
        if (!"PENDING".equals(payment.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending payments can be manually verified.");
        }

        payment.setStatus("VERIFIED");
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    private BusPassApplication findPassengerApplication(
            long applicationId,
            long accountId) {
        return applicationRepository
                .findByApplicationIdAndPassengerAccountId(applicationId, accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Application not found."));
    }

    private String validateReference(String reference) {
        if (reference == null || reference.isBlank()) {
            throw badRequest("UPI transaction reference is required.");
        }
        String normalized = reference.trim();
        if (normalized.length() > MAX_REFERENCE_LENGTH
                || normalized.chars().anyMatch(Character::isISOControl)) {
            throw badRequest(
                    "UPI transaction reference must be at most 128 characters.");
        }
        return normalized;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
