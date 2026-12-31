package com.pmpml.pmpml_smartpass;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final SessionSecurity sessionSecurity;

    public AuthController(
            AuthService authService,
            SessionSecurity sessionSecurity) {
        this.authService = authService;
        this.sessionSecurity = sessionSecurity;
    }

    @GetMapping("/me")
    public AuthStatusResponse getCurrentSession(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String csrfToken = sessionSecurity.ensureCsrfToken(session);
        Long accountId = sessionSecurity.getAccountId(session);

        if (accountId == null) {
            return authService.anonymousStatus(csrfToken);
        }

        try {
            return authService.getStatus(accountId, csrfToken);
        } catch (org.springframework.web.server.ResponseStatusException e) {
            session.invalidate();
            HttpSession replacement = request.getSession(true);
            return authService.anonymousStatus(
                    sessionSecurity.ensureCsrfToken(replacement));
        }
    }

    @PostMapping("/login")
    public AuthStatusResponse login(
            @RequestBody LoginRequest loginRequest,
            @RequestHeader(name = "X-CSRF-TOKEN", required = false) String csrfToken,
            HttpServletRequest request) {
        sessionSecurity.requireValidCsrfToken(request, csrfToken);
        LoginAccount account = authService.login(loginRequest);

        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(
                SessionSecurity.ACCOUNT_ID_ATTRIBUTE, account.getAccountId());
        String rotatedCsrfToken =
                sessionSecurity.rotateCsrfToken(session);
        return authService.getStatus(account.getAccountId(), rotatedCsrfToken);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(name = "X-CSRF-TOKEN", required = false) String csrfToken,
            HttpServletRequest request) {
        sessionSecurity.requireValidCsrfToken(request, csrfToken);
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }
}
