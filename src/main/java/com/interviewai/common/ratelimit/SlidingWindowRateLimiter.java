package com.interviewai.common.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window rate limiter keyed by an arbitrary string (user id,
 * IP address, ...). It protects the paid AI endpoints from being hammered.
 *
 * <p>State is per application instance, which is enough for a single-node
 * deployment; a multi-node setup would move the counters to Redis.
 */
public class SlidingWindowRateLimiter {

    /** Result of an acquire attempt. */
    public record Decision(boolean allowed, long retryAfterSeconds) {
    }

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int maxRequests;
    private final long windowMillis;
    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxRequests, Duration window) {
        this(maxRequests, window, Clock.systemUTC());
    }

    public SlidingWindowRateLimiter(int maxRequests, Duration window, Clock clock) {
        if (maxRequests < 1) {
            throw new IllegalArgumentException("maxRequests must be at least 1");
        }
        this.maxRequests = maxRequests;
        this.windowMillis = window.toMillis();
        this.clock = clock;
    }

    public Decision tryAcquire(String key) {
        long now = clock.millis();
        long cutoff = now - windowMillis;

        if (hits.size() > CLEANUP_THRESHOLD) {
            evictIdle(cutoff);
        }

        Deque<Long> queue = hits.computeIfAbsent(key, k -> new ArrayDeque<>());

        synchronized (queue) {
            while (!queue.isEmpty() && queue.peekFirst() <= cutoff) {
                queue.pollFirst();
            }

            if (queue.size() >= maxRequests) {
                long waitMillis = queue.peekFirst() + windowMillis - now;
                long retryAfter = Math.max(1, (waitMillis + 999) / 1000);
                return new Decision(false, retryAfter);
            }

            queue.addLast(now);
            return new Decision(true, 0);
        }
    }

    private void evictIdle(long cutoff) {
        hits.entrySet().removeIf(entry -> {
            Deque<Long> queue = entry.getValue();
            synchronized (queue) {
                return queue.isEmpty() || queue.peekLast() <= cutoff;
            }
        });
    }
}
