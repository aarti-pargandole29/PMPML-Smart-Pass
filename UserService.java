

package com.pmpml.pmpml_smartpass;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final LoginAccountRepository accountRepository;

    public UserService(
            UserRepository userRepository,
            LoginAccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public User registerProfile(
            long accountId,
            PassengerProfileRequest request) {
        validateRequest(request);

        LoginAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Please log in to continue."));

        String email = request.getEmail().trim().toLowerCase();
        String mobile = request.getMobile().trim();
        requireAccountIdentifierMatch(account, email, mobile);
        ensureContactsAvailable(account, email, mobile);

        if (userRepository.findByAccountAccountId(accountId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A passenger profile already exists.");
        }
        ensureNoDuplicateProfile(email, mobile, null);

        User user = new User();
        applyProfile(user, request, email, mobile);
        user.setAccount(account);
        account.setEmail(email);
        account.setMobile(mobile);
        accountRepository.save(account);

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account or passenger profile already uses this email or mobile number.",
                    e);
        }
    }

    @Transactional
    public User updateProfile(long accountId, PassengerProfileRequest request) {
        validateRequest(request);
        LoginAccount account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Please log in to continue."));
        User user = userRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Passenger profile not found."));

        String email = request.getEmail().trim().toLowerCase();
        String mobile = request.getMobile().trim();
        ensureContactsAvailable(account, email, mobile);
        ensureNoDuplicateProfile(email, mobile, user.getUserId());

        applyProfile(user, request, email, mobile);
        account.setEmail(email);
        account.setMobile(mobile);
        accountRepository.save(account);

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account or passenger profile already uses this email or mobile number.",
                    e);
        }
    }

    @Transactional(readOnly = true)
    public User getProfile(long accountId) {
        return userRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Passenger profile not found."));
    }

    private void validateRequest(PassengerProfileRequest request) {
        if (request == null
                || isBlank(request.getFullName())
                || request.getDateOfBirth() == null
                || isBlank(request.getGender())
                || isBlank(request.getMobile())
                || isBlank(request.getEmail())
                || isBlank(request.getAddress())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Complete all passenger profile fields.");
        }

        if (!request.getMobile().trim().matches("[0-9]{10}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a valid 10-digit mobile number.");
        }
        if (!request.getEmail().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Enter a valid email address.");
        }
    }

    private void requireAccountIdentifierMatch(
            LoginAccount account,
            String email,
            String mobile) {
        boolean matchesEmail = account.getEmail() != null
                && account.getEmail().equalsIgnoreCase(email);
        boolean matchesMobile = account.getMobile() != null
                && account.getMobile().equals(mobile);

        if (!matchesEmail && !matchesMobile) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Use the email or mobile number you used to create your login account.");
        }
    }

    private void ensureContactsAvailable(
            LoginAccount account,
            String email,
            String mobile) {
        accountRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getAccountId().equals(account.getAccountId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email already belongs to another account.");
            }
        });
        accountRepository.findByMobile(mobile).ifPresent(existing -> {
            if (!existing.getAccountId().equals(account.getAccountId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Mobile number already belongs to another account.");
            }
        });
    }

    private void ensureNoDuplicateProfile(
            String email,
            String mobile,
            Long currentUserId) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getUserId().equals(currentUserId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email already has a passenger profile.");
            }
        });
        userRepository.findByMobile(mobile).ifPresent(existing -> {
            if (!existing.getUserId().equals(currentUserId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Mobile number already has a passenger profile.");
            }
        });
    }

    private void applyProfile(
            User user,
            PassengerProfileRequest request,
            String email,
            String mobile) {
        user.setFullName(request.getFullName().trim());
        user.setDateOfBirth(request.getDateOfBirth());
        user.setGender(request.getGender());
        user.setMobile(mobile);
        user.setEmail(email);
        user.setAddress(request.getAddress().trim());
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
