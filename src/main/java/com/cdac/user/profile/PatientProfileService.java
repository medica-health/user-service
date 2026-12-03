package com.cdac.user.profile;

import com.cdac.user.client.AppointmentServiceClient;
import com.cdac.user.client.AuthServiceClient;
import com.cdac.user.common.ApiException;
import com.cdac.user.profile.dto.PatientProfileDtos.PatientLookupResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.PatientSummaryResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.ProfileResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.UpdateProfileRequest;
import com.cdac.user.security.CurrentUser;
import com.cdac.user.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Patient profile rules (SRS 4.2, design 9.4). SKELETON: each method documents its steps and
 * throws 501 until implemented.
 */
@Service
public class PatientProfileService {

    private final PatientProfileRepository profiles;
    private final AuthServiceClient auth;
    private final AppointmentServiceClient appointments;

    public PatientProfileService(PatientProfileRepository profiles, AuthServiceClient auth,
                                 AppointmentServiceClient appointments) {
        this.profiles = profiles;
        this.auth = auth;
        this.appointments = appointments;
    }

    /**
     * FR-PAT-1, 2: the signed-in patient's profile.
     *
     * <p>TODO:
     * <ol>
     *   <li>{@code profiles.findById(me.id())}; if missing, save a new empty {@link PatientProfile}
     *       ("create on first use", design 9.4).</li>
     *   <li>Add {@code lat}/{@code lng} with {@code GeoPoints.lat/lng(profile.getLocation())}.</li>
     *   <li>Map to {@link ProfileResponse}.</li>
     * </ol>
     */
    @Transactional
    public ProfileResponse getOwnProfile(CurrentUser me) {
        throw ApiException.notImplemented("FR-PAT-1");
    }

    /**
     * FR-PAT-1, 2: replace the editable fields of the signed-in patient's profile.
     *
     * <p>TODO:
     * <ol>
     *   <li>Reject {@code lat} without {@code lng} (or the reverse) with 400.</li>
     *   <li>Load or create the profile, copy every field from the request, save.</li>
     *   <li>{@code profile.setLocation(GeoPoints.of(lat, lng))}: nulls clear the saved location.</li>
     *   <li>Return the updated profile (same shape as {@link #getOwnProfile}).</li>
     * </ol>
     */
    @Transactional
    public ProfileResponse updateOwnProfile(CurrentUser me, UpdateProfileRequest request) {
        throw ApiException.notImplemented("FR-PAT-1");
    }

    /**
     * FR-PAT-4: find a patient by email for front-desk booking (receptionist or admin).
     *
     * <p>TODO:
     * <ol>
     *   <li>{@code auth.findByEmail(email)} (lower-cased). Missing, disabled or not role PATIENT: 404
     *       "Patient not found" (the receptionist then books a walk-in; UC-7).</li>
     *   <li>Add {@code dateOfBirth} from the local profile, if any, so the receptionist can confirm identity.</li>
     * </ol>
     */
    public PatientLookupResponse lookupByEmail(String email) {
        throw ApiException.notImplemented("FR-PAT-4");
    }

    /**
     * FR-RX-3: patients the signed-in doctor has treated, optionally filtered by name or email.
     *
     * <p>TODO:
     * <ol>
     *   <li>{@code appointments.treatedPatientIds(doctorId)}: ids of patients with at least one
     *       CHECKED_IN or COMPLETED appointment with this doctor.</li>
     *   <li>{@code auth.findUsers(ids)} for names, emails and phones; filter by {@code q}
     *       (case-insensitive contains on name or email).</li>
     *   <li>Page in memory (the lists are small) and map to {@link PatientSummaryResponse}.</li>
     * </ol>
     */
    public PageResponse<PatientSummaryResponse> treatedPatients(CurrentUser doctor, String q, Pageable pageable) {
        throw ApiException.notImplemented("FR-RX-3");
    }

    /**
     * FR-RX-3: a patient's summary for a treating doctor (or an admin).
     *
     * <p>TODO:
     * <ol>
     *   <li>A DOCTOR must have treated the patient: {@code appointments.hasTreated(doctorId, patientId)}.
     *       If not, answer <b>404</b>, not 403, so the patient's existence isn't revealed (NFR-SEC-4).</li>
     *   <li>{@code auth.findUser(patientId)} for identity; 404 if it isn't a PATIENT.</li>
     *   <li>Combine with the local profile; compute {@code age} from date of birth.</li>
     * </ol>
     */
    public PatientSummaryResponse summaryFor(CurrentUser viewer, UUID patientId) {
        throw ApiException.notImplemented("FR-RX-3");
    }
}
