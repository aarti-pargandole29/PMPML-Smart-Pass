
package com.pmpml.pmpml_smartpass;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/passengers")
public class RegistrationController {

    private final UserService userService;
    private final SessionSecurity sessionSecurity;

    public RegistrationController(
            UserService userService,
            SessionSecurity sessionSecurity) {
        this.userService = userService;
        this.sessionSecurity = sessionSecurity;
    }

    @GetMapping("/me")
    public PassengerProfileResponse getProfile(HttpServletRequest request) {
        long accountId = sessionSecurity.requireAccountId(request);
        return PassengerProfileResponse.from(userService.getProfile(accountId));
    }

    @PostMapping("/register")
    public PassengerProfileResponse registerProfile(
            @RequestBody PassengerProfileRequest profileRequest,
            @RequestHeader(name = "X-CSRF-TOKEN", required = false) String csrfToken,
            HttpServletRequest request) {
        sessionSecurity.requireValidCsrfToken(request, csrfToken);
        long accountId = sessionSecurity.requireAccountId(request);
        return PassengerProfileResponse.from(
                userService.registerProfile(accountId, profileRequest));
    }

    @PutMapping("/me")
    public PassengerProfileResponse updateProfile(
            @RequestBody PassengerProfileRequest profileRequest,
            @RequestHeader(name = "X-CSRF-TOKEN", required = false) String csrfToken,
            HttpServletRequest request) {
        sessionSecurity.requireValidCsrfToken(request, csrfToken);
        long accountId = sessionSecurity.requireAccountId(request);
        return PassengerProfileResponse.from(
                userService.updateProfile(accountId, profileRequest));
    }
}
