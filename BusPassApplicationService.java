package com.pmpml.pmpml_smartpass;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class BusPassApplicationService {

    private static final long MAX_DOCUMENT_SIZE = 5L * 1024 * 1024;
    private static final BigDecimal ONE_DAY_FEE = new BigDecimal("70.00");
    private static final BigDecimal MONTHLY_FEE = new BigDecimal("300.00");

    private final BusPassApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public BusPassApplicationService(
            BusPassApplicationRepository applicationRepository,
            UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BusPassApplication submit(
            long accountId,
            BusPassApplicationRequest request,
            MultipartFile studentDocument,
            MultipartFile ageProof) {
        if (request == null) {
            throw badRequest("Application details are required.");
        }
        if (userRepository.findByAccountAccountId(accountId).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Complete passenger registration before applying.");
        }

        String category = normalize(request.getCategory());
        validateDetails(request, category);
        BigDecimal feeAmount = calculateFee(request.getDuration());
        MultipartFile evidence = selectEvidence(category, studentDocument, ageProof);
        byte[] evidenceBytes = validateAndReadDocument(evidence);

        BusPassApplication application = new BusPassApplication();
        application.setPassengerAccountId(accountId);
        application.setAadhaarLast4(request.getAadhaarLast4().trim());
        application.setCategory(category);
        if ("Student".equals(category)) {
            application.setInstitution(request.getInstitution().trim());
            application.setStudentId(request.getStudentId().trim());
        }
        application.setFromStop(request.getFromStop().trim());
        application.setToStop(request.getToStop().trim());
        application.setDuration(request.getDuration().trim());
        application.setFeeAmount(feeAmount);
        application.setStatus("Pending");
        if (evidenceBytes != null) {
            application.setEvidenceDocument(evidenceBytes);
            application.setEvidenceContentType(detectContentType(evidenceBytes));
        }

        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<PassengerApplicationResponse> listForPassenger(long accountId) {
        return applicationRepository
                .findSummariesByPassengerAccountIdOrderByApplicationDateDesc(accountId);
    }

    private void validateDetails(
            BusPassApplicationRequest request,
            String category) {
        if (!"Student".equals(category)
                && !"General".equals(category)
                && !"Senior Citizen".equals(category)) {
            throw badRequest("Choose Student, General, or Senior Citizen.");
        }
        if (request.getAadhaarLast4() == null
                || !request.getAadhaarLast4().trim().matches("[0-9]{4}")) {
            throw badRequest("Enter exactly four Aadhaar digits.");
        }
        if (isBlank(request.getFromStop()) || request.getFromStop().trim().length() > 100
                || isBlank(request.getToStop()) || request.getToStop().trim().length() > 100) {
            throw badRequest("Starting and destination stops are required (maximum 100 characters).");
        }
        if (request.getFromStop().trim().equalsIgnoreCase(request.getToStop().trim())) {
            throw badRequest("Starting stop and destination cannot be the same.");
        }
        if (!"One Day".equals(request.getDuration())
                && !"Monthly".equals(request.getDuration())) {
            throw badRequest("Choose a valid pass duration.");
        }

        if ("Student".equals(category)
                && (isBlank(request.getInstitution())
                || request.getInstitution().trim().length() > 200
                || isBlank(request.getStudentId())
                || request.getStudentId().trim().length() > 100)) {
            throw badRequest(
                    "School/college name and student ID are required for Student applications.");
        }
    }

    private BigDecimal calculateFee(String duration) {
        return switch (duration) {
            case "One Day" -> ONE_DAY_FEE;
            case "Monthly" -> MONTHLY_FEE;
            default -> throw badRequest("Choose a valid pass duration.");
        };
    }

    private MultipartFile selectEvidence(
            String category,
            MultipartFile studentDocument,
            MultipartFile ageProof) {
        boolean hasStudentDocument = hasFile(studentDocument);
        boolean hasAgeProof = hasFile(ageProof);

        if ("Student".equals(category)) {
            if (!hasStudentDocument || hasAgeProof) {
                throw badRequest(
                        "Student applications require a student ID document only.");
            }
            return studentDocument;
        }
        if ("Senior Citizen".equals(category)) {
            if (!hasAgeProof || hasStudentDocument) {
                throw badRequest(
                        "Senior Citizen applications require an age proof document only.");
            }
            return ageProof;
        }
        if (hasStudentDocument || hasAgeProof) {
            throw badRequest("General applications do not accept category proof documents.");
        }
        return null;
    }

    private byte[] validateAndReadDocument(MultipartFile file) {
        if (file == null) {
            return null;
        }
        if (file.isEmpty()) {
            throw badRequest("The uploaded document is empty.");
        }
        if (file.getSize() > MAX_DOCUMENT_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.CONTENT_TOO_LARGE,
                    "The uploaded document must be 5 MB or smaller.");
        }

        try {
            byte[] bytes = file.getBytes();
            if (bytes.length == 0 || bytes.length > MAX_DOCUMENT_SIZE
                    || detectContentType(bytes) == null) {
                throw badRequest(
                        "Upload a valid JPG, PNG, or PDF document (maximum 5 MB).");
            }
            return bytes;
        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read the uploaded document.",
                    exception);
        }
    }

    private String detectContentType(byte[] bytes) {
        if (bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A) {
            return "image/png";
        }
        if (bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (bytes.length >= 5
                && bytes[0] == '%'
                && bytes[1] == 'P'
                && bytes[2] == 'D'
                && bytes[3] == 'F'
                && bytes[4] == '-') {
            return "application/pdf";
        }
        return null;
    }

    private boolean hasFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
