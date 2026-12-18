package pl.training.workshop.m7.s03_breakresponsibilities.step2;

import java.util.Optional;

import pl.training.workshop.m7.s03_breakresponsibilities.BookingRequest;

/**
 * Reguły walidacji prośby o rezerwację - właściciel: dział obsługi klienta (krok 1, Extract Class).
 *
 * Zwraca komunikat PIERWSZEGO naruszenia, w tej samej kolejności co start: e-mail, brak miejsc,
 * format miejsca. Zmiana kolejności kontroli zmieniłaby komunikat dla prośby,
 * która narusza dwie reguły naraz (test "niepoprawny e-mail ma pierwszenstwo").
 */
final class BookingValidator {
    Optional<String> firstError(BookingRequest request) {
        if (request.email() == null || !request.email().contains("@")) {
            return Optional.of("ERROR: niepoprawny e-mail");
        }
        if (request.seats().isEmpty()) {
            return Optional.of("ERROR: brak miejsc");
        }
        for (String seat : request.seats()) {
            if (!seat.matches("[A-L][0-9]{1,2}")) {
                return Optional.of("ERROR: niepoprawne miejsce " + seat);
            }
        }
        return Optional.empty();
    }
}
