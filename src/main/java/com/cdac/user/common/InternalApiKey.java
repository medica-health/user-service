package com.cdac.user.common;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InternalApiKey {
    private final byte[] configuredKey;

    public InternalApiKey(@Value("${app.internal-api-key}") String configuredKey) {
        this.configuredKey = configuredKey.getBytes(StandardCharsets.UTF_8);
    }

    public void requireValid(String suppliedKey) {
        if (suppliedKey == null || !MessageDigest.isEqual(
                configuredKey, suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw ApiException.unauthorized("Invalid or missing internal API key");
        }
    }
}
