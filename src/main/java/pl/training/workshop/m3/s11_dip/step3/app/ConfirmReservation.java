package pl.training.workshop.m3.s11_dip.step3.app;

import pl.training.workshop.m3.s11_dip.Reservation;

/**
 * Krok 3 (rozwiązanie): Extract Interface z potrzeby i Move Method do adaptera. Polityka zależy
 * tylko od własnego portu {@link CustomerNotifier} i nie importuje niczego z {@code infra}.
 * <p>Sterowanie nadal płynie {@code app -> infra} ({@code confirm} woła {@code notifier}, a ten SMTP),
 * ale zależność w kodzie źródłowym odwróciła się: to {@code infra} importuje {@code app}. To jest
 * DIP: przepływ sterowania i kierunek zależności rozeszły się.
 * <p>Efekt: politykę testuje się lambdą zamiast SMTP, a zmiana kanału na SMS to nowy adapter i zmiana
 * w {@code Main}, bez dotykania tej klasy.
 */
public final class ConfirmReservation {
    private final CustomerNotifier notifier;

    public ConfirmReservation(CustomerNotifier notifier) {
        this.notifier = notifier;
    }

    public String confirm(Reservation reservation) {
        if (reservation.seats() < 1) {
            throw new IllegalArgumentException("rezerwacja bez miejsc");
        }
        String message = "Rezerwacja: " + reservation.title() + ", " + reservation.start()
                + ", miejsc: " + reservation.seats() + ". Zaplac w ciagu 15 minut.";
        notifier.notifyCustomer(reservation.email(), message);
        return "potwierdzono: " + reservation.email();
    }
}
