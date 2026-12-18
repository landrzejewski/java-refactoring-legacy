package pl.training.workshop.m9.s10_microservice_readiness;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Symulowana sieć do {@link FakeLoyaltyService}. Każde wywołanie przesuwa fałszywy zegar o opóźnienie albo
 * o limit czasu. Zachowanie kolejnych wywołań ustala test: odpowiedź po zadanym czasie albo awaria.
 * Gdy opóźnienie przekracza limit, usługa i tak przetwarza żądanie - gubi się tylko odpowiedź.
 */
final class SimulatedTransport implements Transport {
    private final ManualClock clock;
    private final FakeLoyaltyService service;
    private final Deque<Duration> script = new ArrayDeque<>();
    private Duration defaultLatency = Duration.ofMillis(50);
    int calls;

    /** Znacznik awarii w skrypcie: połączenie odrzucone, żądanie nie dociera do usługi. */
    static final Duration FAILURE = Duration.ofNanos(-1);

    SimulatedTransport(ManualClock clock, FakeLoyaltyService service) {
        this.clock = clock;
        this.service = service;
    }

    /** Kolejne wywołania: opóźnienie odpowiedzi albo {@link #FAILURE}. Po wyczerpaniu skryptu - domyślne. */
    SimulatedTransport then(Duration... behaviours) {
        script.addAll(java.util.List.of(behaviours));
        return this;
    }

    /** Zachowanie wszystkich wywołań po wyczerpaniu skryptu. */
    SimulatedTransport always(Duration behaviour) {
        defaultLatency = behaviour;
        return this;
    }

    @Override
    public String send(String request, Duration timeout) {
        calls++;
        Duration behaviour = script.isEmpty() ? defaultLatency : script.poll();
        if (behaviour.equals(FAILURE)) {
            clock.advance(Duration.ofMillis(10));
            throw new TransportException("connection refused");
        }
        String response = service.handle(request);
        if (behaviour.compareTo(timeout) > 0) {
            clock.advance(timeout);
            throw new TransportTimeout("no response within " + timeout.toMillis() + " ms");
        }
        clock.advance(behaviour);
        return response;
    }
}
