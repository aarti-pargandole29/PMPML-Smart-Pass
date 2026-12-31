package com.pmpml.pmpml_smartpass;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class AuthService {

    private final LoginAccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            LoginAccountRepository accountRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public LoginAccount login(LoginRequest request) {
        if (request == null || request.getIdentifier() == null
                || request.getPassword() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email/mobile and password are required.");
        }

        String identifier = request.getIdentifier().trim();
        String password = request.getPassword();
        boolean emailIdentifier = identifier.contains("@");

        if (emailIdentifier) {
            identifier = identifier.toLowerCase();
            if (!identifier.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Enter a valid email address or 10-digit mobile number.");
            }
        } else if (!identifier.matches("[0-9]{10}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a valid email address or 10-digit mobile number.");
        }

        Optional<LoginAccount> existingAccount = findAccount(identifier, emailIdentifier);
        if (existingAccount.isPresent()) {
            LoginAccount account = existingAccount.get();
            if (!passwordEncoder.matches(password, account.getPasswordHash())) {
                throw invalidCredentials();
            }
            return account;
        }

        Optional<User> legacyProfile = emailIdentifier
                ? userRepository.findByEmailIgnoreCase(identifier)
                : userRepository.findByMobile(identifier);

        if (legacyProfile.isPresent()) {
            User user = legacyProfile.get();
            String legacyHash = user.getPasswordHash();

            if (legacyHash == null || legacyHash.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This existing passenger profile has no password and cannot be safely claimed. Contact support to link it.");
            }
            if (!passwordEncoder.matches(password, legacyHash)) {
                throw invalidCredentials();
            }

            ensureLegacyContactsAvailable(user);
            LoginAccount migratedAccount = new LoginAccount();
            migratedAccount.setEmail(user.getEmail().trim().toLowerCase());
            migratedAccount.setMobile(user.getMobile());
            migratedAccount.setPasswordHash(legacyHash);
            try {
                accountRepository.saveAndFlush(migratedAccount);
                user.setAccount(migratedAccount);
                userRepository.save(user);
                return migratedAccount;
            } catch (DataIntegrityViolationException e) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "The passenger profile's email or mobile is already linked to another account.",
                        e);
            }
        }

        validateNewPassword(password);
        LoginAccount account = new LoginAccount();
        if (emailIdentifier) {
            account.setEmail(identifier);
        } else {
            account.setMobile(identifier);
        }
        account.setPasswordHash(passwordEncoder.encode(password));

        try {
            return accountRepository.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account already exists for this email or mobile number. Please log in with its password.",
                    e);
        }
    }

    @Transactional(readOnly = true)
    public AuthStatusResponse getStatus(long accountId, String csrfToken) {
        LoginAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Session account no longer exists."));
        Optional<User> profile =
                userRepository.findByAccountAccountId(accountId);

        return new AuthStatusResponse(
                true,
                profile.isPresent(),
                profile.map(User::getFullName).orElse(null),
                account.getEmail(),
                account.getMobile(),
                csrfToken);
    }

    public AuthStatusResponse anonymousStatus(String csrfToken) {
        return new AuthStatusResponse(
                false, false, null, null, null, csrfToken);
    }

    private Optional<LoginAccount> findAccount(
            String identifier,
            boolean emailIdentifier) {
        return emailIdentifier
                ? accountRepository.findByEmailIgnoreCase(identifier)
                : accountRepository.findByMobile(identifier);
    }

    private void ensureLegacyContactsAvailable(User user) {
        accountRepository.findByEmailIgnoreCase(user.getEmail())
                .ifPresent(account -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "The passenger profile's email is already linked to an account.");
                });
        accountRepository.findByMobile(user.getMobile())
                .ifPresent(account -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "The passenger profile's mobile is already linked to an account.");
                });
    }

    private void validateNewPassword(String password) {
        if (password.isBlank() || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New account passwords must be at least 8 characters and no more than 72 UTF-8 bytes.");
        }
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "Invalid email/mobile or password.");
    }
}
