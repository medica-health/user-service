package com.cdac.user.client;

import com.cdac.user.common.ApiResponse;
import com.cdac.user.security.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Calls auth-service's internal user directory. auth-service owns identities (name, email, phone,
 * role, enabled); nobody else reads the auth schema.
 *
 * <p>Contract (auth-service, {@code internal/InternalUserController}):
 * <ul>
 *   <li>{@code GET  /api/internal/users/{id}} → {@link UserSummary} or 404</li>
 *   <li>{@code GET  /api/internal/users/by-email?email=} → {@link UserSummary} or 404</li>
 *   <li>{@code POST /api/internal/users/batch} body {@code { ids: [...] }} → {@code [UserSummary]}</li>
 * </ul>
 */
@Component
public class AuthServiceClient {

    private final RestClient http;

    public AuthServiceClient(InternalClients clients, @Value("${app.services.auth-url}") String baseUrl) {
        this.http = clients.forService(baseUrl);
    }

    public Optional<UserSummary> findUser(UUID id) {
        return getOptional("/api/internal/users/{id}", id);
    }

    public Optional<UserSummary> findByEmail(String email) {
        return getOptional("/api/internal/users/by-email?email={email}", email);
    }

    public List<UserSummary> findUsers(Collection<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        ApiResponse<List<UserSummary>> body = http.post().uri("/api/internal/users/batch")
                .body(new BatchRequest(List.copyOf(ids)))
                .retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return body == null || body.data() == null ? List.of() : body.data();
    }

    private Optional<UserSummary> getOptional(String uri, Object... vars) {
        ApiResponse<UserSummary> body = http.get().uri(uri, vars)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> { })   // 404 -> empty
                .body(new ParameterizedTypeReference<>() { });
        return Optional.ofNullable(body).map(ApiResponse::data);
    }

    /** The public part of an auth.users row. */
    public record UserSummary(UUID id, String email, String fullName, String phone, Role role,
                              boolean enabled, boolean emailVerified) {
    }

    record BatchRequest(List<UUID> ids) {
    }
}
