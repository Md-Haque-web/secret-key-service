package com.example.secretservice;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory, process-local secret store.
 *
 * Trade-off (be ready to state this explicitly in review): secrets are
 * lost on restart and are NOT shared across multiple app instances.
 * That's acceptable for a single-node local demo. For production with
 * more than one instance behind a load balancer, this would need to
 * move to a shared store (Redis is the natural fit -- GETDEL is a
 * single atomic command that does exactly what consume() does here).
 */
@Component
public class InMemorySecretStore implements SecretStore {

    private final ConcurrentHashMap<String, String> secrets = new ConcurrentHashMap<>();

    @Override
    public String save(String secretValue) {
        String id = UUID.randomUUID().toString();
        secrets.put(id, secretValue);
        return id;
    }

    @Override
    public Optional<String> consume(String id) {
        // ConcurrentHashMap.remove(key) is a single atomic operation:
        // it returns the previous value AND removes it in one step.
        // If two threads call this with the same id at the same time,
        // the JVM guarantees only one of them gets a non-null result --
        // the other gets null, exactly matching "first GET wins, rest get 404".
        String value = secrets.remove(id);
        return Optional.ofNullable(value);
    }
}
