package com.example.secretservice;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemorySecretStoreTest {

    @Test
    void onlyOneConcurrentCallerCanConsumeTheSecret() throws InterruptedException {
        InMemorySecretStore store = new InMemorySecretStore();
        String id = store.save("top-secret-value");

        int threadCount = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                try {
                    startGate.await(); // line every thread up, release together
                    if (store.consume(id).isPresent()) {
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        startGate.countDown(); // fire all 50 at once
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        // No matter how many threads race for it, exactly one wins.
        assertEquals(1, successCount.get());
    }
}
