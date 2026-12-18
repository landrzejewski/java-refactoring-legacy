package pl.training.workshop.m4.s05_inlinevariable.start;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

import pl.training.workshop.m4.s05_inlinevariable.Ticket;

/**
 * Start: wystawianie biletów. Metoda issue ma sześć zmiennych lokalnych i część z nich wygląda
 * na zbędny szum, bo każda jest użyta raz albo dwa razy.
 *
 * <p>Co tu jest do zrobienia: zmienną, której nazwa nic nie dodaje, warto wkleić (Inline Variable).
 * Ale wklejenie zmienia, ile razy i kiedy liczy się jej wyrażenie, a jawny typ zmiennej bywa
 * informacją dla kompilatora, a nie ozdobą.
 *
 * <p>Na co patrzeć przy każdej zmiennej: czy wyrażenie ma efekt uboczny (nextNumber zmienia stan
 * obiektu), czy zależy od chwili wywołania (clock), czy typ zmiennej różni się od typu wyrażenia
 * (zwróć uwagę na dwie metody money o tej samej nazwie). Test używa zegara, który tyka przy każdym
 * odczycie, więc wykryje każde dodatkowe wywołanie.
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
        String label = "Bilet " + code + ", cena " + money(price)
                + ", oplata " + money(ONLINE_FEE_GROSZE);
        Instant holdUntil = issuedAt.plus(HOLD);
        return new Ticket(code, label, issuedAt, holdUntil);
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
