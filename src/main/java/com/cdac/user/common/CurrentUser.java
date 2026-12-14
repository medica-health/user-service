package com.cdac.user.common;

import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;

public record CurrentUser(UUID id) {
    public static CurrentUser from(Jwt jwt) {
        String subject = jwt.getSubject();
        if (subject == null) {
            throw ApiException.unauthorized("Invalid user identifier in access token");
        }
        try {
            return new CurrentUser(UUID.fromString(subject));
        } catch (IllegalArgumentException exception) {
            throw ApiException.unauthorized("Invalid user identifier in access token");
        }
    }
}
