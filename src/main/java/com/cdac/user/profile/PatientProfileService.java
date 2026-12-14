package com.cdac.user.profile;

import com.cdac.user.common.ApiException;
import com.cdac.user.common.GeoPoints;
import java.time.Year;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PatientProfileService {
    private final PatientProfileRepository profiles;

    public PatientProfileService(PatientProfileRepository profiles) {
        this.profiles = profiles;
    }

    @Transactional
    public PatientProfileResponse get(UUID userId) {
        PatientProfile profile = profiles.findById(userId)
                .orElseGet(() -> profiles.save(new PatientProfile(userId)));
        return toResponse(profile);
    }

    @Transactional
    public PatientProfileResponse update(UUID userId, PatientProfileRequest request) {
        validateCoordinates(request);

        PatientProfile profile = profiles.findById(userId)
                .orElseGet(() -> new PatientProfile(userId));
        if (profile.getPatientId() == null && hasFourPhoneDigits(request.phoneNumber())) {
            profile.setPatientId(nextPatientId(request.phoneNumber()));
        }
        apply(profile, request);
        return toResponse(profiles.save(profile));
    }

    @Transactional
    public PatientProfileResponse create(PatientProfileRequest request) {
        validateCoordinates(request);
        if (!hasFourPhoneDigits(request.phoneNumber())) {
            throw ApiException.badRequest("phoneNumber must contain at least four digits");
        }

        PatientProfile profile = new PatientProfile(UUID.randomUUID());
        profile.setPatientId(nextPatientId(request.phoneNumber()));
        apply(profile, request);
        return toResponse(profiles.save(profile));
    }

    private String nextPatientId(String phoneNumber) {
        String phoneDigits = phoneNumber.replaceAll("\\D", "");
        String lastFourDigits = phoneDigits.substring(phoneDigits.length() - 4);
        long sequence = profiles.nextPatientIdSequence();
        if (sequence > 99_999) {
            throw ApiException.conflict("Patient ID sequence has reached its five-digit limit");
        }
        return Year.now() + lastFourDigits + String.format(Locale.ROOT, "%05d", sequence);
    }

    private boolean hasFourPhoneDigits(String phoneNumber) {
        return phoneNumber != null && phoneNumber.replaceAll("\\D", "").length() >= 4;
    }

    private void validateCoordinates(PatientProfileRequest request) {
        if ((request.lat() == null) != (request.lng() == null)) {
            throw ApiException.badRequest("lat and lng must be provided together");
        }
    }

    private void apply(PatientProfile profile, PatientProfileRequest request) {
        profile.setDateOfBirth(request.dateOfBirth());
        profile.setPhoneNumber(request.phoneNumber());
        profile.setGender(request.gender());
        profile.setAddressLine1(request.addressLine1());
        profile.setAddressLine2(request.addressLine2());
        profile.setCity(request.city());
        profile.setState(request.state());
        profile.setPostalCode(request.postalCode());
        profile.setCountry(request.country());
        profile.setEmergencyContactName(request.emergencyContactName());
        profile.setEmergencyContactPhone(request.emergencyContactPhone());
        profile.setLocation(GeoPoints.of(request.lat(), request.lng()));
    }

    @Transactional(readOnly = true)
    public PatientLocationResponse getLocation(UUID userId) {
        PatientProfile profile = profiles.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Patient location not found"));
        Double lat = GeoPoints.lat(profile.getLocation());
        Double lng = GeoPoints.lng(profile.getLocation());
        if (lat == null || lng == null) {
            throw ApiException.notFound("Patient location not found");
        }
        return new PatientLocationResponse(profile.getId(), profile.getPatientId(), lat, lng);
    }

    private PatientProfileResponse toResponse(PatientProfile profile) {
        return new PatientProfileResponse(
                profile.getId(),
                profile.getPatientId(),
                profile.getDateOfBirth(),
                profile.getPhoneNumber(),
                profile.getGender(),
                profile.getAddressLine1(),
                profile.getAddressLine2(),
                profile.getCity(),
                profile.getState(),
                profile.getPostalCode(),
                profile.getCountry(),
                profile.getEmergencyContactName(),
                profile.getEmergencyContactPhone(),
                GeoPoints.lat(profile.getLocation()),
                GeoPoints.lng(profile.getLocation()));
    }
}
