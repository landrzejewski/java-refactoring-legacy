package pl.training.workshop.m6.s08_state.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m6.s08_state.Payments;
import pl.training.workshop.m6.s08_state.ReservationActions;
import pl.training.workshop.m6.s08_state.Status;

/**
 * Start: każda operacja sprawdza status warunkami i sama go zmienia.
 *
 * <p>Reguły przejść NEW -&gt; PAID -&gt; USED, NEW -&gt; EXPIRED i NEW/PAID -&gt; CANCELLED są
 * rozsiane po czterech metodach. Żeby odpowiedzieć na pytanie „co wolno zrobić z opłaconą
 * rezerwacją?”, trzeba przeczytać całą klasę. Nowy status (np. „zawieszona”) oznacza zmianę
 * każdej operacji, a {@link #cancel()} już teraz ma łańcuch {@code if/else if}, który rośnie
 * z każdym stanem.
 *
 * <p>Co trzeba zachować przy każdej zmianie: komunikat wyjątku „cannot X in STATUS”, to, że
 * po wyjątku status i efekty się nie zmieniają, oraz kolejność w {@link #pay()}: najpierw
 * bramka, potem status, potem efekt. Wszystko to opisuje tabela w {@code S08EquivalenceTest}.
 */
public final class Reservation implements ReservationActions {
    private final String id;
    private final Payments payments;
    private final List<String> effects = new ArrayList<>();
    private Status status = Status.NEW;

    public Reservation(String id, Payments payments) {
        this.id = id;
        this.payments = payments;
    }

    @Override
    public void pay() {
        if (status != Status.NEW) {
            throw new IllegalStateException("cannot pay in " + status);
        }
        payments.charge(id); // jeśli bramka rzuci wyjątek, status zostaje NEW
        status = Status.PAID;
        effects.add("charged");
    }

    @Override
    public void use() {
        if (status != Status.PAID) {
            throw new IllegalStateException("cannot use in " + status);
        }
        status = Status.USED;
        effects.add("gate opened");
    }

    @Override
    public void expire() {
        if (status != Status.NEW) {
            throw new IllegalStateException("cannot expire in " + status);
        }
        status = Status.EXPIRED;
        effects.add("seats released");
    }

    @Override
    public void cancel() {
        // Jedna operacja, dwa różne zachowania zależne od stanu i trzecia gałąź na błąd.
        if (status == Status.NEW) {
            status = Status.CANCELLED;
            effects.add("seats released");
        } else if (status == Status.PAID) {
            status = Status.CANCELLED;
            effects.add("refund");
            effects.add("seats released");
        } else {
            throw new IllegalStateException("cannot cancel in " + status);
        }
    }

    @Override
    public Status status() {
        return status;
    }

    @Override
    public List<String> effects() {
        return List.copyOf(effects);
    }
}
