package pl.training.exercises.m4.ex02_parcel_cost;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Zegar, który przy każdym odczycie podaje kolejną chwilę z listy (ostatnią powtarza). Pozwala pokazać,
 * że dwa odczyty zegara to dwie chwile. Liczy też odczyty.
 */
final class TickingClock extends Clock {
    private final Deque<Instant> instants;
    private final ZoneId zone;
    private int reads;

    TickingClock(ZoneId zone, List<Instant> instants) {
        this.zone = zone;
        this.instants = new ArrayDeque<>(instants);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Instant instant() {
        reads++;
        return instants.size() > 1 ? instants.pop() : instants.peek();
    }

    int reads() {
        return reads;
    }
}
