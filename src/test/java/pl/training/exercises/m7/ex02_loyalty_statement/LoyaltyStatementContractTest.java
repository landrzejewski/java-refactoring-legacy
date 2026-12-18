package pl.training.exercises.m7.ex02_loyalty_statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static pl.training.exercises.m7.ex02_loyalty_statement.PointsEntry.earned;
import static pl.training.exercises.m7.ex02_loyalty_statement.PointsEntry.redeemed;

import java.time.YearMonth;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Kontrakt zestawienia punktów. Wspólny dla start (Twój kod) i solution. */
abstract class LoyaltyStatementContractTest {
    private static final YearMonth MARCH = YearMonth.of(2026, 3);

    protected abstract StatementGenerator newGenerator();

    private final StatementGenerator generator = newGenerator();

    @Test
    @DisplayName("zestawienie marca: naliczone i wykorzystane w miesiącu, saldo z całej historii")
    void monthlyStatement() {
        var history = List.of(
                earned("2026-01-10", 400, "2027-01-10"),
                earned("2026-03-01", 120, "2027-03-01"),     // pierwszy dzień miesiąca liczy się do marca
                redeemed("2026-03-31", 100),                 // ostatni dzień też
                earned("2026-04-01", 999, "2027-04-01"));    // po miesiącu - pomijany
        assertEquals(new Statement(120, 100, 420, 0, "BRONZE", 480), generator.forMonth(history, MARCH));
    }

    @Test
    @DisplayName("punkty wygasające w kwietniu, gdy saldo je pokrywa")
    void expiringNextMonth() {
        var history = List.of(earned("2025-04-15", 300, "2026-04-15"), earned("2026-02-01", 50, "2027-02-01"));
        assertEquals(300, generator.forMonth(history, MARCH).expiringNextMonth());
    }

    /**
     * Łapie: przestawienie etapów w obiekcie metody (limit przed odjęciem wykorzystań) albo przeniesienie limitu
     * do środka pętli. Wygasa najwyżej tyle, ile zostało po wszystkich wykorzystaniach w historii. Druga historia
     * ma naliczenie PO wykorzystaniu: limit sprawdzany na końcu każdego obrotu pętli obciąłby wygasające do 50.
     */
    @Test
    @DisplayName("nie wygaśnie więcej, niż zostało po wykorzystaniach - limit liczony po całej historii")
    void expiringIsCappedAtBalanceAfterRedemptions() {
        var history = List.of(earned("2025-04-15", 300, "2026-04-15"), redeemed("2026-03-20", 250));
        Statement statement = generator.forMonth(history, MARCH);
        assertEquals(50, statement.balance());
        assertEquals(50, statement.expiringNextMonth());

        var laterEarning = List.of(earned("2025-04-15", 300, "2026-04-15"), redeemed("2026-03-20", 250),
                earned("2026-03-25", 200, "2027-03-25"));
        Statement later = generator.forMonth(laterEarning, MARCH);
        assertEquals(250, later.balance());
        assertEquals(250, later.expiringNextMonth());
    }

    @Test
    @DisplayName("poziom liczony z 12 miesięcy: od 1 kwietnia 2025 do końca marca 2026; 1000 pkt to już SILVER")
    void tierFromTwelveMonths() {
        var history = List.of(
                earned("2025-03-31", 5000, "2026-03-31"),   // dzień przed oknem 12 miesięcy
                earned("2025-04-01", 600, "2026-12-01"),
                earned("2026-03-15", 400, "2027-03-15"));
        Statement statement = generator.forMonth(history, MARCH);
        assertEquals("SILVER", statement.tier());
        assertEquals(4000, statement.pointsToNextTier());
    }

    @Test
    @DisplayName("GOLD od 5000 punktów w roku, bez brakujących punktów")
    void goldTier() {
        Statement statement = generator.forMonth(List.of(earned("2026-03-02", 5000, "2027-03-02")), MARCH);
        assertEquals("GOLD", statement.tier());
        assertEquals(0, statement.pointsToNextTier());
    }

    @Test
    @DisplayName("pusta historia: zera i BRONZE")
    void emptyHistory() {
        assertEquals(new Statement(0, 0, 0, 0, "BRONZE", 1000), generator.forMonth(List.of(), MARCH));
    }

    /** Łapie: obiekt metody trzymany w polu generatora - drugie zestawienie zaczęłoby od sum pierwszego. */
    @Test
    @DisplayName("dwa zestawienia z tego samego generatora są niezależne")
    void repeatedCallsAreIndependent() {
        var history = List.of(earned("2026-03-01", 120, "2027-03-01"));
        Statement first = generator.forMonth(history, MARCH);
        generator.forMonth(List.of(earned("2026-03-05", 7000, "2027-03-05")), MARCH);
        assertEquals(first, generator.forMonth(history, MARCH));
    }

    @Test
    @DisplayName("200 klientów równolegle na jednym generatorze daje to samo co sekwencyjnie")
    void parallelCallsMatchSequential() {
        List<List<PointsEntry>> histories = IntStream.rangeClosed(1, 200)
                .mapToObj(i -> List.of(earned("2026-03-0" + (i % 9 + 1), i * 10, "2026-04-20"), redeemed("2026-03-25", i)))
                .toList();
        var sequential = histories.stream().map(h -> newGenerator().forMonth(h, MARCH)).toList();
        var parallel = histories.parallelStream().map(h -> generator.forMonth(h, MARCH)).toList();
        long different = IntStream.range(0, histories.size()).filter(i -> !sequential.get(i).equals(parallel.get(i))).count();
        assertEquals(0, different, "liczba klientów z innym zestawieniem przy wywołaniach równoległych");
    }
}
