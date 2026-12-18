package pl.training.workshop.m6.s08_state.step1;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s08_state.Payments;
import pl.training.workshop.m6.s08_state.ReservationActions;
import pl.training.workshop.m6.s08_state.Status;

/**
 * Krok 1: pole {@code Status status} zastąpione obiektem stanu (rola Kontekstu i Stanu
 * jeszcze bez zachowania).
 *
 * <p>Co się zmieniło:
 * <ul>
 *   <li>pole {@code state} typu {@code ReservationState}; na razie stan zna tylko swój
 *       {@link Status}, więc warunki w operacjach porównują {@code state.status()};</li>
 *   <li>stany to stałe enum: {@code NewState}, {@code PaidState} i jeden {@code ClosedState}
 *       dla trzech stanów końcowych, bo zachowują się tak samo (każde przejście jest błędem);</li>
 *   <li>Extract Method: {@code charge()}, {@code moveTo(next)} i {@code record(effect)} -
 *       to jedyne rzeczy, które stany będą robić z kontekstem.</li>
 * </ul>
 *
 * <p>Co bez zmian: wszystkie warunki, komunikaty, kolejność "bramka - status - efekt".
 * Ten krok niczego jeszcze nie upraszcza; przygotowuje miejsce, do którego krok 2 i 3
 * przeniosą gałęzie warunków.
 */
public final class Reservation implements ReservationActions {
    private final String id;
    private final Payments payments;
    private final List<String> effects = new ArrayList<>();
    private ReservationState state = NewState.INSTANCE;

    public Reservation(String id, Payments payments) {
        this.id = id;
        this.payments = payments;
    }

    @Override
    public void pay() {
        if (state.status() != Status.NEW) {
            throw new IllegalStateException("cannot pay in " + state.status());
        }
        charge();
        moveTo(PaidState.INSTANCE);
        record("charged");
    }

    @Override
    public void use() {
        if (state.status() != Status.PAID) {
            throw new IllegalStateException("cannot use in " + state.status());
        }
        moveTo(ClosedState.USED);
        record("gate opened");
    }

    @Override
    public void expire() {
        if (state.status() != Status.NEW) {
            throw new IllegalStateException("cannot expire in " + state.status());
        }
        moveTo(ClosedState.EXPIRED);
        record("seats released");
    }

    @Override
    public void cancel() {
        if (state.status() == Status.NEW) {
            moveTo(ClosedState.CANCELLED);
            record("seats released");
        } else if (state.status() == Status.PAID) {
            moveTo(ClosedState.CANCELLED);
            record("refund");
            record("seats released");
        } else {
            throw new IllegalStateException("cannot cancel in " + state.status());
        }
    }

    @Override
    public Status status() {
        return state.status();
    }

    @Override
    public List<String> effects() {
        return List.copyOf(effects);
    }

    private void charge() {
        payments.charge(id);
    }

    private void moveTo(ReservationState next) {
        state = next;
    }

    private void record(String effect) {
        effects.add(effect);
    }

    /** Stan - na razie tylko etykieta; operacje dostanie w krokach 2 i 3. */
    private sealed interface ReservationState permits NewState, PaidState, ClosedState {
        Status status();
    }

    private enum NewState implements ReservationState {
        INSTANCE;

        @Override
        public Status status() {
            return Status.NEW;
        }
    }

    private enum PaidState implements ReservationState {
        INSTANCE;

        @Override
        public Status status() {
            return Status.PAID;
        }
    }

    /** Stany końcowe - żadne przejście nie jest dozwolone. */
    private enum ClosedState implements ReservationState {
        USED(Status.USED), EXPIRED(Status.EXPIRED), CANCELLED(Status.CANCELLED);

        private final Status status;

        ClosedState(Status status) {
            this.status = status;
        }

        @Override
        public Status status() {
            return status;
        }
    }
}
