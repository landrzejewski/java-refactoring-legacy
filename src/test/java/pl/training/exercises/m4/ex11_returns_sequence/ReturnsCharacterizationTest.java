package pl.training.exercises.m4.ex11_returns_sequence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/**
 * Testy charakteryzujące działu zwrotów - krok 1 sekwencji, wspólne dla start (Twój kod) i solution.
 * Słuchawki doręczone 1 czerwca, 2 sztuki po 149.00. Ostatni dzień na zwrot bez wady: 14 czerwca.
 */
abstract class ReturnsCharacterizationTest {
    private static final LocalDate DELIVERED = LocalDate.of(2026, 6, 1);

    private final EventLog log = new EventLog();
    private boolean declineRefund;
    private ReturnsDesk desk;

    protected abstract ReturnsDesk newDesk(RefundGateway gateway, Mailer mailer);

    @BeforeEach
    void setUp() {
        desk = newDesk((orderId, amount) -> {
            log.record((declineRefund ? "refund DECLINED " : "refund ") + orderId + " " + amount);
            return !declineRefund;
        }, (to, subject, body) -> log.record("mail " + to + " | " + subject + " | " + body));
        desk.addOrderLine("ZAM-7", "anna@example.com", "SLUCHAWKI", 2, new BigDecimal("149.00"), DELIVERED);
        desk.addStock("SLUCHAWKI", 10);
    }

    @Test
    @DisplayName("zwrot bez wady: kwota minus 9.99, towar wraca na stan, kolejność: bramka, mail")
    void ordinaryReturn() {
        assertEquals("ZWR-1", desk.processReturn("ZAM-7", "SLUCHAWKI", 1, "ROZMIAR", DELIVERED.plusDays(5)));
        assertEquals(List.of("refund ZAM-7 139.01",
                "mail anna@example.com | Zwrot ZAM-7 | Zwrócimy 139.01 zł za 1 x SLUCHAWKI"), log.events());
        assertEquals(11, desk.stockOf("SLUCHAWKI"));
    }

    @Test
    @DisplayName("reklamacja (WADA): pełna kwota, towar nie wraca na stan")
    void defectReturn() {
        desk.processReturn("ZAM-7", "SLUCHAWKI", 2, "WADA", DELIVERED.plusDays(5));
        assertEquals("refund ZAM-7 298.00", log.events().getFirst());
        assertEquals(10, desk.stockOf("SLUCHAWKI"));
    }

    /** Łapie {@code isBefore} zamiast {@code !isAfter} przy porządkowaniu warunku terminu. */
    @Test
    @DisplayName("13 dni po doręczeniu wolno, 14 dni już nie")
    void returnPeriodBoundary() {
        desk.processReturn("ZAM-7", "SLUCHAWKI", 1, "ROZMIAR", DELIVERED.plusDays(13));
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> desk.processReturn("ZAM-7", "SLUCHAWKI", 1, "ROZMIAR", DELIVERED.plusDays(14)));
        assertEquals("minął termin zwrotu dla ZAM-7", error.getMessage());
    }

    @Test
    @DisplayName("reklamacja nie ma terminu")
    void defectHasNoDeadline() {
        assertEquals("ZWR-1", desk.processReturn("ZAM-7", "SLUCHAWKI", 1, "WADA", DELIVERED.plusDays(200)));
    }

    @Test
    @DisplayName("nie można zwrócić więcej, niż zostało: 2 kupione, 1 zwrócona, 2 kolejne odrzucone")
    void cannotReturnMoreThanBought() {
        desk.processReturn("ZAM-7", "SLUCHAWKI", 1, "ROZMIAR", DELIVERED.plusDays(1));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk.processReturn("ZAM-7", "SLUCHAWKI", 2, "ROZMIAR", DELIVERED.plusDays(1)));
        assertEquals("niepoprawna liczba sztuk: 2", error.getMessage());
    }

    @Test
    @DisplayName("nieznana pozycja: błąd z kluczem pozycji, bez zwrotu")
    void unknownLine() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> desk.processReturn("ZAM-7", "MYSZ", 1, "ROZMIAR", DELIVERED));
        assertEquals("nieznana pozycja ZAM-7/MYSZ", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    /** Łapie przeniesienie zapisu zwrotu albo stanu przed wywołanie bramki. */
    @Test
    @DisplayName("odmowa bramki: bez maila, stan i licznik zwrotów bez zmian, numer nie przepada")
    void declinedRefundChangesNothing() {
        declineRefund = true;
        assertThrows(IllegalStateException.class,
                () -> desk.processReturn("ZAM-7", "SLUCHAWKI", 2, "ROZMIAR", DELIVERED.plusDays(1)));
        assertEquals(10, desk.stockOf("SLUCHAWKI"));
        declineRefund = false;
        assertEquals("ZWR-1", desk.processReturn("ZAM-7", "SLUCHAWKI", 2, "ROZMIAR", DELIVERED.plusDays(1)));
    }
}
