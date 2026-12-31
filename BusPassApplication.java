package com.pmpml.pmpml_smartpass;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bus_pass_applications")
public class BusPassApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long applicationId;

    @Column(name = "passenger_account_id", nullable = false)
    private Long passengerAccountId;

    @Column(name = "aadhaar_last_four", nullable = false, length = 4)
    private String aadhaarLast4;

    @Column(nullable = false, length = 20)
    private String category;

    @Column(length = 200)
    private String institution;

    @Column(name = "student_id", length = 100)
    private String studentId;

    @Column(name = "from_stop", nullable = false, length = 100)
    private String fromStop;

    @Column(name = "to_stop", nullable = false, length = 100)
    private String toStop;

    @Column(nullable = false, length = 20)
    private String duration;

    @Column(name = "fee_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal feeAmount;

    @Column(name = "application_status", nullable = false, length = 30)
    private String status;

    @Column(name = "application_date", nullable = false)
    private LocalDateTime applicationDate;

    @Lob
    @Column(name = "evidence_document", columnDefinition = "LONGBLOB")
    private byte[] evidenceDocument;

    @Column(name = "evidence_content_type", length = 100)
    private String evidenceContentType;

    public BusPassApplication() {
    }

    @PrePersist
    void setDefaults() {
        if (status == null) {
            status = "Pending";
        }
        if (applicationDate == null) {
            applicationDate = LocalDateTime.now();
        }
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public Long getPassengerAccountId() {
        return passengerAccountId;
    }

    public void setPassengerAccountId(Long passengerAccountId) {
        this.passengerAccountId = passengerAccountId;
    }

    public String getAadhaarLast4() {
        return aadhaarLast4;
    }

    public void setAadhaarLast4(String aadhaarLast4) {
        this.aadhaarLast4 = aadhaarLast4;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFromStop() {
        return fromStop;
    }

    public void setFromStop(String fromStop) {
        this.fromStop = fromStop;
    }

    public String getToStop() {
        return toStop;
    }

    public void setToStop(String toStop) {
        this.toStop = toStop;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public void setFeeAmount(BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public byte[] getEvidenceDocument() {
        return evidenceDocument;
    }

    public void setEvidenceDocument(byte[] evidenceDocument) {
        this.evidenceDocument = evidenceDocument;
    }

    public String getEvidenceContentType() {
        return evidenceContentType;
    }

    public void setEvidenceContentType(String evidenceContentType) {
        this.evidenceContentType = evidenceContentType;
    }
}
