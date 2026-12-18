package pl.training.workshop.m4.s05_inlinevariable.step2;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

import pl.training.workshop.m4.s05_inlinevariable.Ticket;

/**
 * Krok 2: Inline Variable dla holdUntil.
 *
 * <p>Co się zmieniło: wyrażenie {@code issuedAt.plus(HOLD)} trafiło do wywołania konstruktora.
 * Ten ruch jest bezpieczny, bo wyrażenie czyta ZMIENNĄ issuedAt, która zapamiętała jeden odczyt
 * zegara. Gdyby wcześniej wkleić issuedAt, ten sam ruch dałby dwa różne odczyty czasu,
 * a rezerwacja trzymałaby o sekundę za długo.
 *
 * <p>Bez zmian: wynik. number i issuedAt zostają. issuedAt jest użyte dwa razy, więc po wklejeniu
 * zegar zostałby odczytany dwa razy. number jest użyte raz, ale w code, które jest użyte dwa razy:
 * wklejenie obu dałoby dwa wywołania nextNumber() i dwa różne numery na jednym bilecie.
 */
public final class TicketIssuer {
    private static final Duration HOLD = Duration.ofMinutes(15);
    private static final int ONLINE_FEE_GROSZE = 200;

    private final Clock clock;
    private int lastNumber;

    public TicketIssuer(Clock clock) {
        this.clock = clock;
    }

    public Ticket issue(String screeningCode, int format) {
        int number = nextNumber();
        Instant issuedAt = clock.instant();
        String code = screeningCode + "-" + number;
        double price = basePrice(format);
        return new Ticket(code,
                "Bilet " + code + ", cena " + money(price)
                        + ", oplata " + money(ONLINE_FEE_GROSZE),
                issuedAt, issuedAt.plus(HOLD));
    }

    private int nextNumber() {
        lastNumber++;
        return lastNumber;
    }

    private static int basePrice(int format) {
        return switch (format) {
            case 3 -> 40;
            case 2 -> 32;
            default -> 25;
        };
    }

    /** Kwota w złotych. */
    private static String money(double zloty) {
        return String.format(Locale.ROOT, "%.2f", zloty);
    }

    /** Kwota w groszach - ta sama nazwa, inna jednostka. */
    private static String money(int grosze) {
        return String.format(Locale.ROOT, "%d.%02d", grosze / 100, grosze % 100);
    }
}
