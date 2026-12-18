package pl.training.workshop.m6.s15_command.start;

import java.util.Locale;
import java.util.Map;

import pl.training.workshop.shared.Money;

/**
 * Start: konsola kasjera jako dyspozytor warunkowy (conditional dispatcher) - łańcuch
 * {@code if} po nazwie komendy, a w każdej gałęzi pełna logika i zmiana stanu kasy.
 *
 * <p>Komendy: {@code SELL <liczba> <tytuł>}, {@code REFUND <tytuł>}, {@code REPORT}. Nazwa jest
 * normalizowana przez {@code toUpperCase(Locale.ROOT)}, więc {@code sell} i {@code SELL}
 * działają tak samo. Błędne polecenie zwraca komunikat i nie zmienia stanu.
 *
 * <p>Co boli w utrzymaniu:
 * <ul>
 *   <li>{@code handle} rośnie z każdą komendą: nowa komenda to kolejny {@code else if}
 *       w tej samej metodzie, obok niezwiązanych z nią gałęzi;</li>
 *   <li>jednej komendy nie da się sprawdzić ani użyć osobno, bo jej kod nie ma nazwy;</li>
 *   <li>cennik, stan kasy i rozbiór polecenia są wymieszane w jednej klasie;</li>
 *   <li>zestaw komend jest zaszyty w kodzie, więc nie można go zmienić bez edycji tej metody.</li>
 * </ul>
 *
 * <p>Znane słabości zachowane celowo (refaktoryzacja ich nie naprawia): {@code SELL} z liczbą
 * większą niż {@code Integer.MAX_VALUE} kończy się {@code NumberFormatException}, a
 * {@code REFUND} przyjmuje zwrot filmu, którego w tej sesji nie sprzedano.
 */
public final class CashierConsole {
    private static final Map<String, Money> PRICES = Map.of(
            "Diuna", Money.of("40.00"),
            "Kraina Lodu", Money.of("32.00"),
            "Amator", Money.of("25.00"));

    private Money cash = Money.ZERO;
    private int tickets;

    public String handle(String line) {
        String[] parts = line.strip().split(" ", 2);
        String command = parts[0].toUpperCase(Locale.ROOT); // normalizacja nazwy - część kontraktu
        String args = parts.length > 1 ? parts[1] : "";
        // Dyspozytor: każda gałąź to cała obsługa jednej komendy.
        if (command.equals("SELL")) {
            String[] sell = args.split(" ", 2);
            if (sell.length < 2 || !sell[0].matches("\\d+")) {
                return "Blad: SELL <liczba> <tytul>";
            }
            int quantity = Integer.parseInt(sell[0]);
            Money price = PRICES.get(sell[1]);
            if (price == null) {
                return "Blad: nieznany film " + sell[1];
            }
            Money total = price.times(quantity);
            cash = cash.plus(total);
            tickets += quantity;
            return "Sprzedano " + quantity + " x " + sell[1] + " = " + total;
        } else if (command.equals("REFUND")) {
            Money price = PRICES.get(args);
            if (price == null) {
                return "Blad: nieznany film " + args;
            }
            if (tickets == 0) {
                return "Blad: brak biletow do zwrotu";
            }
            cash = cash.minus(price);
            tickets--;
            return "Zwrot 1 x " + args + " = " + price;
        } else if (command.equals("REPORT")) {
            return "Kasa: " + cash + ", biletow: " + tickets;
        }
        return "Nieznana komenda: " + parts[0];
    }
}
