package com.example.secretservice;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class Dtos {

    public static class CreateSecretRequest {
        @NotBlank(message = "secret must not be blank")
        @Size(max = 10_000, message = "secret must be at most 10,000 characters")
        private String secret;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
    }

    public static class CreateSecretResponse {
        private final String id;
        private final String url;

        public CreateSecretResponse(String id, String url) {
            this.id = id;
            this.url = url;
        }
        public String getId() { return id; }
        public String getUrl() { return url; }
    }

    public static class SecretResponse {
        private final String secret;

        public SecretResponse(String secret) {
            this.secret = secret;
        }
        public String getSecret() { return secret; }
    }

    public static class ErrorResponse {
        private final String message;

        public ErrorResponse(String message) {
            this.message = message;
        }
        public String getMessage() { return message; }
    }
}
