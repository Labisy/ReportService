package ru.stepchenkov._util.config.thread;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

@Component
public class DbConcurrencyGate {

    private final Semaphore semaphore;

    public DbConcurrencyGate(@Value("${spring.datasource.hikari.maximum-pool-size}") int maxPoolSize) {
        this.semaphore = new Semaphore(maxPoolSize);
    }

    public <T> T withPermit(Supplier<T> query) {
        try {
            semaphore.acquire();
            return query.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("DB-permit", e);
        } finally {
            semaphore.release();
        }
    }
}