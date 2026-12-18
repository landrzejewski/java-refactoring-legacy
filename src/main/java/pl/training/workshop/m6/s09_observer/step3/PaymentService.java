package pl.training.workshop.m6.s09_observer.step3;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

import pl.training.workshop.m6.s09_observer.Payment;

/**
 * Krok 3: Podmiot (Subject) z {@link #subscribe} - serwis nie zna już żadnego konkretnego odbiorcy.
 *
 * <p>Co się zmieniło: konstruktor jest bezargumentowy, z importów zniknęły {@code Mailer},
 * {@code SmsGateway} i {@code LoyaltyProgram}. Odbiorców rejestruje z zewnątrz
 * {@link PaymentServices#standard}. {@code subscribe} zwraca {@link Subscription}, którego
 * {@code close()} usuwa dokładnie tę jedną rejestrację.
 *
 * <p>Kontrakt (bez zmian względem start): synchronicznie, w kolejności subskrypcji, fail-fast.
 * Nowe w kontrakcie: iteracja po migawce listy ({@code CopyOnWriteArrayList}) - odbiorca
 * wyrejestrowany w trakcie publikacji dostanie jeszcze bieżące zdarzenie.
 *
 * <p>Kiedy to przesada: przy jednym, dwóch stałych odbiorcach bezpośrednie wywołania są
 * łatwiejsze do śledzenia. Obserwator ukrywa przepływ sterowania - z kodu {@link #confirm}
 * nie widać, co stanie się po zdarzeniu, trzeba zajrzeć do korzenia kompozycji.
 */
public final class PaymentService {
    private final List<Registration> listeners = new CopyOnWriteArrayList<>();
    private final List<String> paid = new ArrayList<>();

    public Subscription subscribe(PaymentListener listener) {
        Registration registration = new Registration(Objects.requireNonNull(listener, "listener"));
        listeners.add(registration);
        AtomicBoolean active = new AtomicBoolean(true); // drugie close() nic nie robi
        return () -> {
            if (active.compareAndSet(true, false)) {
                listeners.remove(registration);
            }
        };
    }

    public void confirm(Payment payment) {
        if (payment.amount().amount().signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        paid.add(payment.reservationId());
        ReservationPaid event = new ReservationPaid(
                payment.reservationId(), payment.email(), payment.phone(), payment.amount());
        for (Registration registration : listeners) { // migawka listy, bez try/catch (fail-fast)
            registration.listener().onPaid(event);
        }
    }

    public List<String> paid() {
        return List.copyOf(paid);
    }

    /**
     * Osobny obiekt na każde subscribe - ten sam odbiorca zapisany dwa razy to dwie rejestracje.
     *
     * <p>Celowo klasa, a nie rekord: {@code remove} porównuje przez {@code equals}. Rekord
     * z tym samym odbiorcą byłby równy innej rejestracji, więc {@code close()} mógłby usunąć
     * pierwszą pasującą, cudzą rejestrację i zmienić kolejność powiadomień.
     */
    private static final class Registration {
        private final PaymentListener listener;

        private Registration(PaymentListener listener) {
            this.listener = listener;
        }

        PaymentListener listener() {
            return listener;
        }
    }
}
