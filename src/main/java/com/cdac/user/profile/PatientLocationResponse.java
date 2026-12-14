package com.cdac.user.profile;

import java.util.UUID;

public record PatientLocationResponse(UUID userId, String patientId, Double lat, Double lng) {
}
