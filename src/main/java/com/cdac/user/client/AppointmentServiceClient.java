package com.cdac.user.client;

import com.cdac.user.common.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Calls appointment-service, which knows who treated whom (FR-RX-3).
 *
 * <p>Contract (appointment-service, {@code internal/InternalAppointmentController}):
 * <ul>
 *   <li>{@code GET /api/internal/appointments/treated?doctorId=&patientId=} → {@code { treated: boolean }}</li>
 *   <li>{@code GET /api/internal/appointments/treated-patients?doctorId=} → patient ids</li>
 * </ul>
 * "Treated" means at least one CHECKED_IN or COMPLETED appointment with that doctor.
 */
@Component
public class AppointmentServiceClient {

    private final RestClient http;

    public AppointmentServiceClient(InternalClients clients,
                                    @Value("${app.services.appointment-url}") String baseUrl) {
        this.http = clients.forService(baseUrl);
    }

    public boolean hasTreated(UUID doctorId, UUID patientId) {
        ApiResponse<Map<String, Boolean>> body = http.get()
                .uri("/api/internal/appointments/treated?doctorId={d}&patientId={p}", doctorId, patientId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body != null && body.data() != null && Boolean.TRUE.equals(body.data().get("treated"));
    }

    public List<UUID> treatedPatientIds(UUID doctorId) {
        ApiResponse<List<UUID>> body = http.get()
                .uri("/api/internal/appointments/treated-patients?doctorId={d}", doctorId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body == null || body.data() == null ? List.of() : body.data();
    }
}
