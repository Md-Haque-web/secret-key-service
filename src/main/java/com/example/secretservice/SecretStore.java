package com.example.secretservice;

import java.util.Optional;

/**
 * Storage abstraction for secrets. Kept as an interface so the backing
 * store (in-memory, file, embedded DB) can be swapped without touching
 * the service/controller layer.
 */
public interface SecretStore {

    /**
     * Stores a secret under a newly generated id and returns that id.
     */
    String save(String secretValue);

    /**
     * Atomically retrieves AND deletes the secret in one step.
     * Returns empty if the id never existed or was already consumed.
     *
     * This must be a single atomic operation -- NOT a separate
     * "check if exists" followed by "delete" -- otherwise two
     * concurrent requests for the same id could both succeed.
     */
    Optional<String> consume(String id);
}
