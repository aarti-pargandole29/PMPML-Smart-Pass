package com.pmpml.pmpml_smartpass;

import java.time.LocalDate;

public record PassengerProfileResponse(
        Long userId,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String mobile,
        String email,
        String address) {

    public static PassengerProfileResponse from(User user) {
        return new PassengerProfileResponse(
                user.getUserId(),
                user.getFullName(),
                user.getDateOfBirth(),
                user.getGender(),
                user.getMobile(),
                user.getEmail(),
                user.getAddress());
    }
}
