package com.pmpml.pmpml_smartpass;

public class PaymentReferenceRequest {

    private Long applicationId;
    private String transactionReference;

    public PaymentReferenceRequest() {
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
}
