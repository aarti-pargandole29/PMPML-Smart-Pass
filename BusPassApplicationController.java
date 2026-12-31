package com.pmpml.pmpml_smartpass;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/pass-applications")
public class BusPassApplicationController {

    private final BusPassApplicationService applicationService;
    private final SessionSecurity sessionSecurity;

    public BusPassApplicationController(
            BusPassApplicationService applicationService,
            SessionSecurity sessionSecurity) {
        this.applicationService = applicationService;
        this.sessionSecurity = sessionSecurity;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BusPassApplicationResponse> submitApplication(
            @RequestPart("application")
            BusPassApplicationRequest application,
            @RequestPart(value = "studentDocument", required = false)
            MultipartFile studentDocument,
            @RequestPart(value = "ageProof", required = false)
            MultipartFile ageProof,
            @RequestHeader(name = "X-CSRF-TOKEN", required = false)
            String csrfToken,
            HttpServletRequest request) {
        sessionSecurity.requireValidCsrfToken(request, csrfToken);
        long accountId = sessionSecurity.requireAccountId(request);
        BusPassApplication saved = applicationService.submit(
                accountId, application, studentDocument, ageProof);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BusPassApplicationResponse.from(saved));
    }

    @GetMapping
    public List<PassengerApplicationResponse> getMyApplications(
            HttpServletRequest request) {
        long accountId = sessionSecurity.requireAccountId(request);
        return applicationService.listForPassenger(accountId);
    }
}
