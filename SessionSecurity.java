package com.pmpml.pmpml_smartpass;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class SessionSecurity {

    public static final String ACCOUNT_ID_ATTRIBUTE =
            SessionSecurity.class.getName() + ".accountId";

    private static final String CSRF_TOKEN_ATTRIBUTE =
            SessionSecurity.class.getName() + ".csrfToken";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String ensureCsrfToken(HttpSession session) {
        String token = (String) session.getAttribute(CSRF_TOKEN_ATTRIBUTE);
        if (token == null) {
            token = createToken();
            session.setAttribute(CSRF_TOKEN_ATTRIBUTE, token);
        }
        return token;
    }

    public String rotateCsrfToken(HttpSession session) {
        String token = createToken();
        session.setAttribute(CSRF_TOKEN_ATTRIBUTE, token);
        return token;
    }

    public void requireValidCsrfToken(
            HttpServletRequest request,
            String suppliedToken) {
        HttpSession session = request.getSession(false);
        String expectedToken = session == null
                ? null
                : (String) session.getAttribute(CSRF_TOKEN_ATTRIBUTE);

        if (expectedToken == null || suppliedToken == null
                || !MessageDigest.isEqual(
                        expectedToken.getBytes(StandardCharsets.UTF_8),
                        suppliedToken.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Invalid or missing CSRF token.");
        }
    }

    public Long getAccountId(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object accountId = session.getAttribute(ACCOUNT_ID_ATTRIBUTE);
        return accountId instanceof Long ? (Long) accountId : null;
    }

    public long requireAccountId(HttpServletRequest request) {
        Long accountId = getAccountId(request.getSession(false));
        if (accountId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please log in to continue.");
        }
        return accountId;
    }

    private String createToken() {
        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
