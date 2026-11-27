package com.example.backend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service 
public class GameRateLimiter {
    private final Map<String, Window> windows = new HashMap<>();

    private final int startMaxRequests;
    private final int gameMaxRequests;
    private final int authMaxRequests;
    private final Duration windowDuration;
    private final int maxKeys;

    public GameRateLimiter(
        @Value("${game.rate-limit.start.max-requests:5}") int startMaxRequests,
        @Value("${game.rate-limit.game.max-requests:120}") int gameMaxRequests,
        @Value("${game.rate-limit.auth.max-requests:5}") int authMaxRequests,
        @Value("${game.rate-limit.window:1m}") Duration windowDuration,
        @Value("${game.rate-limit.max-keys:10000}") int maxKeys
    ) {
        this.startMaxRequests = startMaxRequests;
        this.gameMaxRequests = gameMaxRequests;
        this.authMaxRequests = authMaxRequests;
        this.windowDuration = windowDuration;
        this.maxKeys = maxKeys;
    }

    public synchronized boolean allowStart(String clientKey) {
        return allow(
            "start:" + normalizeClientKey(clientKey),
            startMaxRequests
        );
    }

    public synchronized boolean allowGame(String clientKey) {
        return allow(
            "game:" + normalizeClientKey(clientKey),
            gameMaxRequests
        );
    }

    public synchronized boolean allowLogin(String clientKey) {
        return allow(
            "auth:login:" + normalizeClientKey(clientKey),
            authMaxRequests
        );
    }

    public synchronized boolean allowRegister(String clientKey) {
        return allow(
            "auth:register:" + normalizeClientKey(clientKey),
            authMaxRequests
        );
    }

    public long getRetryAfterSeconds() {
        return Math.max(1, windowDuration.toSeconds());
    }

    private boolean allow(String key, int maxRequests) {
        Instant now = Instant.now();
        removeExpiredWindows(now);

        Window window = windows.get(key);

        if (window == null) {
            if (windows.size() >= maxKeys) {
                return false;
            }

            windows.put(
                key,
                new Window(now.plus(windowDuration), 1)
            );

            return true;
        }

        if (!window.expiresAt().isAfter(now)) {
            windows.put(
                key,
                new Window(now.plus(windowDuration), 1)
            );

            return true;
        }

        if (window.count() >= maxRequests) {
            return false;
        }

        window.increment();
        return true;
    }

    @Scheduled(fixedDelayString = "${game.rate-limit.cleanup-delay-ms:60000}")
    public synchronized void cleanupExpiredWindows() {
        removeExpiredWindows(Instant.now());
    }

    private void removeExpiredWindows(Instant now) {
        Iterator<Map.Entry<String, Window>> iterator = windows.entrySet().iterator();

        while(iterator.hasNext()) {
            Map.Entry<String, Window> entry = iterator.next();

            if (!entry.getValue().expiresAt().isAfter(now)) {
                iterator.remove();
            }
        }
    }

    private String normalizeClientKey(String clientKey) {
        if (clientKey == null || clientKey.isBlank()) {
            return "unknown";
        }

        return clientKey;
    }

    // あるIPアドレスの現在の集計期間を表す
    private static class Window {
        private final Instant expiresAt;
        private int count;

        private Window(Instant expiresAt, int count) {
            this.expiresAt = expiresAt;
            this.count = count;
        }

        private Instant expiresAt() {
            return expiresAt;
        }

        private int count() {
            return count;
        }

        private void increment() {
            count++;
        }
    }
}
