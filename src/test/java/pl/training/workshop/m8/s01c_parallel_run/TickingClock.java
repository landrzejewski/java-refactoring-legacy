package pl.training.workshop.m8.s01c_parallel_run;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Deterministyczny zegar, który przy każdym odczycie przesuwa się o sekundę. Udaje upływ czasu między
 * wywołaniem starej i nowej implementacji - źródło niedeterminizmu w weryfikacji w cieniu.
 */
final class TickingClock extends Clock {
    private Instant now;

    TickingClock(Instant start) {
        this.now = start;
    }

    @Override
    public Instant instant() {
        Instant current = now;
        now = now.plus(Duration.ofSeconds(1));
        return current;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }
}
