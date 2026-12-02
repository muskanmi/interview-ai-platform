package com.interviewai.common;

import com.interviewai.common.ratelimit.SlidingWindowRateLimiter;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SlidingWindowRateLimiterTest {

    /** A clock the test can move forward by hand. */
    private static class MutableClock extends Clock {

        private long millis = 1_000_000L;

        void advance(Duration duration) {
            millis += duration.toMillis();
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochMilli(millis);
        }
    }

    @Test
    void allowsUpToTheLimitThenBlocks() {
        MutableClock clock = new MutableClock();
        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(3, Duration.ofMinutes(1), clock);

        assertThat(limiter.tryAcquire("u1").allowed()).isTrue();
        assertThat(limiter.tryAcquire("u1").allowed()).isTrue();
        assertThat(limiter.tryAcquire("u1").allowed()).isTrue();

        SlidingWindowRateLimiter.Decision blocked = limiter.tryAcquire("u1");
        assertThat(blocked.allowed()).isFalse();
        assertThat(blocked.retryAfterSeconds()).isBetween(1L, 60L);
    }

    @Test
    void keysAreIndependent() {
        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(1, Duration.ofMinutes(1), new MutableClock());

        assertThat(limiter.tryAcquire("a").allowed()).isTrue();
        assertThat(limiter.tryAcquire("a").allowed()).isFalse();
        assertThat(limiter.tryAcquire("b").allowed()).isTrue();
    }

    @Test
    void allowsAgainOnceTheWindowHasPassed() {
        MutableClock clock = new MutableClock();
        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(2, Duration.ofSeconds(30), clock);

        limiter.tryAcquire("u");
        limiter.tryAcquire("u");
        assertThat(limiter.tryAcquire("u").allowed()).isFalse();

        clock.advance(Duration.ofSeconds(31));

        assertThat(limiter.tryAcquire("u").allowed()).isTrue();
    }

    @Test
    void retryAfterShrinksAsTimePasses() {
        MutableClock clock = new MutableClock();
        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter(1, Duration.ofSeconds(60), clock);

        limiter.tryAcquire("u");
        long first = limiter.tryAcquire("u").retryAfterSeconds();

        clock.advance(Duration.ofSeconds(40));
        long later = limiter.tryAcquire("u").retryAfterSeconds();

        assertThat(later).isLessThan(first);
    }

    @Test
    void rejectsInvalidLimit() {
        assertThatThrownBy(() -> new SlidingWindowRateLimiter(0, Duration.ofMinutes(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
