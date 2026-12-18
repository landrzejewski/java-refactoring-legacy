package pl.training.workshop.m8.s10_expandcontract;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Stabilny kontrakt sceny: rezerwacja zapisywana w bazie. Test równoważności sprawdza, że to,
 * co zapisano, wraca po odczycie w niezmienionej postaci - niezależnie od formatu w tabeli.
 */
public record Booking(String id, String email, List<String> seats, Money total) {
    public Booking {
        seats = List.copyOf(seats);
    }
}
