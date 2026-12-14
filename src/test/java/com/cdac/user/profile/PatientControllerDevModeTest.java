package com.cdac.user.profile;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cdac.user.common.ApiExceptionHandler;
import com.cdac.user.config.SecurityConfig;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({PatientController.class, PatientRegistrationController.class})
@TestPropertySource(properties = {
        "app.jwt.secret=local-only-insecure-jwt-secret-change-me-32",
        "app.jwt.issuer=cdac-auth",
        "app.jwt.audience=cdac-api",
        "app.internal-api-key=local-dev-internal-api-key",
        "app.security.authentication-required=false",
        "app.dev-user-id=00000000-0000-0000-0000-000000000001"
})
@org.springframework.context.annotation.Import({SecurityConfig.class, ApiExceptionHandler.class})
class PatientControllerDevModeTest {
    private static final UUID DEV_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientProfileService profiles;

    @Test
    void profileEndpointsWorkWithoutJwtAndUseConfiguredDemoPatient() throws Exception {
        PatientProfileResponse profile = new PatientProfileResponse(
                DEV_USER_ID, "2026000000000", null, null, null, null, null, null,
                null, null, null, null, null, null, null);
        when(profiles.get(DEV_USER_ID)).thenReturn(profile);
        when(profiles.update(org.mockito.ArgumentMatchers.eq(DEV_USER_ID),
                org.mockito.ArgumentMatchers.any(PatientProfileRequest.class)))
                .thenReturn(profile);

        mockMvc.perform(get("/api/patients/me/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(DEV_USER_ID.toString()))
                .andExpect(jsonPath("$.data.patientId").value("2026000000000"));

        mockMvc.perform(put("/api/patients/me/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":\"Bengaluru\"}"))
                .andExpect(status().isOk());

        verify(profiles).get(DEV_USER_ID);
        verify(profiles).update(org.mockito.ArgumentMatchers.eq(DEV_USER_ID),
                org.mockito.ArgumentMatchers.any(PatientProfileRequest.class));
    }

    @Test
    void localAddPatientCreatesProfileWithoutJwt() throws Exception {
        UUID createdId = UUID.fromString("6d3be9c1-bc60-4f4d-a925-492ee1a19867");
        String createdPatientId = "2026628300011";
        PatientProfileResponse created = new PatientProfileResponse(
                createdId, createdPatientId, null, "9458126283", null,
                null, null, "Bengaluru", null, null, null, null, null, 12.9, 77.5);
        when(profiles.create(org.mockito.ArgumentMatchers.any(PatientProfileRequest.class)))
                .thenReturn(created);

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\":\"+91-9876543210\",\"lat\":12.9,\"lng\":77.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.userId").value(createdId.toString()))
                .andExpect(jsonPath("$.data.patientId").value(createdPatientId));

        verify(profiles).create(org.mockito.ArgumentMatchers.any(PatientProfileRequest.class));
    }

    @Test
    void localProfileCanBeSelectedByDemoPatientId() throws Exception {
        UUID userId = UUID.fromString("6d3be9c1-bc60-4f4d-a925-492ee1a19867");
        PatientProfileResponse profile = new PatientProfileResponse(
                userId, "2026456700002", null, null, null, null, null, null,
                null, null, null, null, null, null, null);
        when(profiles.get(userId)).thenReturn(profile);

        mockMvc.perform(get("/api/patients/me/profile")
                        .header("X-Demo-User-Id", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value(userId.toString()));

        verify(profiles).get(userId);
    }
}
