package com.example.secretservice;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SecretService {

    // Constructor injection: explicit dependency, can be final,
    // testable without spinning up Spring at all.
    private final SecretStore secretStore;

    public SecretService(SecretStore secretStore) {
        this.secretStore = secretStore;
    }

    public String createSecret(String secretValue) {
        return secretStore.save(secretValue);
    }

    /**
     * Returns the secret if this is the first (and only) time it's
     * being consumed; empty if it never existed or was already read.
     */
    public Optional<String> consumeSecret(String id) {
        return secretStore.consume(id);
    }
}
