package pl.training.workshop.m2.s01_testdoubles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

/** Test testów: które wersje TicketSale zatrzymuje dany zestaw kontroli. */
final class S01SuiteQualityTest {
    private static final Path START = Path.of("src/main/java/pl/training/workshop/m2/s01_testdoubles/start");
    private static final String REFACTORING = "refaktoryzacja: cena czytana dwa razy";
    private static final String WRONG_TOTAL = "błąd: zła kwota";
    private static final String NO_RECEIPT = "błąd: brak potwierdzenia";
    private static final String DOUBLE_CHARGE = "błąd: podwójne obciążenie";

    private static List<String> rejectedBy(Function<TicketSale.Factory, List<String>> suite) {
        return Variants.all().entrySet().stream()
                .filter(variant -> !suite.apply(variant.getValue()).isEmpty())
                .map(java.util.Map.Entry::getKey)
                .toList();
    }

    @Test
    void startRejectsAHarmlessRefactoringAndMissesTheWrongAmount() {
        assumeTrue(!Files.exists(START.resolve("InMemorySaleRepository.java")), "start podmieniony na późniejszy krok");
        assertEquals(List.of(REFACTORING, NO_RECEIPT, DOUBLE_CHARGE),
                rejectedBy(new pl.training.workshop.m2.s01_testdoubles.start.SaleSuite()::run));
    }

    @Test
    void step1ChecksTheStoredStateAndSurvivesRefactoring() {
        assertEquals(List.of(WRONG_TOTAL), rejectedBy(new pl.training.workshop.m2.s01_testdoubles.step1.SaleSuite()::run));
    }

    @Test
    void step2AlsoSeesTheMissingReceipt() {
        assertEquals(List.of(WRONG_TOTAL, NO_RECEIPT), rejectedBy(new pl.training.workshop.m2.s01_testdoubles.step2.SaleSuite()::run));
    }

    @Test
    void step3CatchesEveryBugAndNothingElse() {
        assertEquals(List.of(WRONG_TOTAL, NO_RECEIPT, DOUBLE_CHARGE),
                rejectedBy(new pl.training.workshop.m2.s01_testdoubles.step3.SaleSuite()::run));
    }
}
