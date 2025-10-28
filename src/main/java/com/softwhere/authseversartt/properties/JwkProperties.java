package com.softwhere.authseversartt.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;


public final class JwkProperties {
    @ConfigurationProperties(prefix = "app.jwk")
    public record Jwk(@NotNull @NotBlank String keyId,@NotNull Resource privatePem, @NotNull Resource publicPem, String dirPath) {
    }


    @ConfigurationProperties(prefix = "app")
    public record App(String issuer) {
    }
}

