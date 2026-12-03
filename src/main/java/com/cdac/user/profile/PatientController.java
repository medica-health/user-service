package com.cdac.user.profile;

import com.cdac.user.common.ApiResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.PatientLookupResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.PatientSummaryResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.ProfileResponse;
import com.cdac.user.profile.dto.PatientProfileDtos.UpdateProfileRequest;
import com.cdac.user.security.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import com.cdac.user.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Patient endpoints under {@code /api/patients} (routed by the gateway to user-service).
 *
 * <table>
 *   <caption>Endpoints</caption>
 *   <tr><th>Method and path</th><th>Who</th><th>FR</th></tr>
 *   <tr><td>GET /api/patients/me/profile</td><td>PATIENT</td><td>FR-PAT-1, 2</td></tr>
 *   <tr><td>PUT /api/patients/me/profile</td><td>PATIENT</td><td>FR-PAT-1, 2</td></tr>
 *   <tr><td>GET /api/patients/lookup?email=</td><td>RECEPTIONIST, ADMIN</td><td>FR-PAT-4</td></tr>
 *   <tr><td>GET /api/patients?q=&amp;page=&amp;size=</td><td>DOCTOR</td><td>FR-RX-3</td></tr>
 *   <tr><td>GET /api/patients/{id}/summary</td><td>DOCTOR (treated only), ADMIN</td><td>FR-RX-3</td></tr>
 * </table>
 *
 * <p>The patient dashboard (FR-PAT-3) is built by the BFF from appointment-service
 * ({@code GET /api/appointments/dashboard}), not here.
 */
@RestController
@RequestMapping("/api/patients")
@Validated
public class PatientController {

    private final PatientProfileService service;

    public PatientController(PatientProfileService service) {
        this.service = service;
    }

    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<ProfileResponse> getOwnProfile(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok("Profile", service.getOwnProfile(CurrentUser.from(jwt)));
    }

    @PutMapping("/me/profile")
    @PreAuthorize("hasRole('PATIENT')")
    public ApiResponse<ProfileResponse> updateOwnProfile(@AuthenticationPrincipal Jwt jwt,
                                                         @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Profile updated", service.updateOwnProfile(CurrentUser.from(jwt), request));
    }

    @GetMapping("/lookup")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ApiResponse<PatientLookupResponse> lookup(@RequestParam @NotBlank @Email String email) {
        return ApiResponse.ok("Patient", service.lookupByEmail(email));
    }

    @GetMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ApiResponse<PageResponse<PatientSummaryResponse>> treatedPatients(@AuthenticationPrincipal Jwt jwt,
                                                                     @RequestParam(required = false) String q,
                                                                     @PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok("Patients", service.treatedPatients(CurrentUser.from(jwt), q, pageable));
    }

    @GetMapping("/{id}/summary")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ApiResponse<PatientSummaryResponse> summary(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return ApiResponse.ok("Patient summary", service.summaryFor(CurrentUser.from(jwt), id));
    }
}
