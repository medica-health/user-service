package com.cdac.user.profile;

import java.time.LocalDate;
import java.util.UUID;

public record PatientProfileResponse(
        UUID userId,
        String patientId,
        LocalDate dateOfBirth,
        String phoneNumber,
        String gender,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        String emergencyContactName,
        String emergencyContactPhone,
        Double lat,
        Double lng) {
}
