package pl.training.workshop.m2.s02_coverage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** Ten sam kod produkcyjny, cztery zestawy testów: pokrycie kontra liczba wykrytych mutantów. */
final class S02CoverageTest {
    private static final Path START = Path.of("src/main/java/pl/training/workshop/m2/s02_coverage/start");

    private static String quality(Function<RefundPolicy, List<String>> suite) {
        var coverage = new Coverage();
        assertEquals(List.of(), suite.apply(new TracedRefundPolicy(coverage)), "poprawny kod musi przejść");
        long killed = Mutants.all().values().stream().filter(mutant -> !suite.apply(mutant).isEmpty()).count();
        return coverage.report() + ", mutanty " + killed + "/" + Mutants.all().size();
    }

    @TestFactory
    Stream<DynamicTest> everySuiteAcceptsTheCorrectCode() {
        return Stream.<Function<RefundPolicy, List<String>>>of(
                        new pl.training.workshop.m2.s02_coverage.start.RefundSuite()::run,
                        new pl.training.workshop.m2.s02_coverage.step1.RefundSuite()::run,
                        new pl.training.workshop.m2.s02_coverage.step2.RefundSuite()::run,
                        new pl.training.workshop.m2.s02_coverage.step3.RefundSuite()::run)
                .map(suite -> DynamicTest.dynamicTest(quality(suite), () ->
                        assertEquals(List.of(), suite.apply(new TracedRefundPolicy(new Coverage())))));
    }

    /** Teza sceny: pełne pokrycie linii i ani jednego wykrytego błędu. Pomijany, gdy start ma już asercje. */
    @Test
    void startCoversEveryLineAndCatchesNothing() throws IOException {
        assumeTrue(!Files.readString(START.resolve("RefundSuite.java")).contains("checks.equal("),
                "start ma już asercje (późniejszy krok albo praca na żywo)");
        assertEquals("linie 5/5, gałęzie 2/4, mutanty 0/5", quality(new pl.training.workshop.m2.s02_coverage.start.RefundSuite()::run));
    }

    @Test
    void step1HasFullLineCoverageAndMissesAlmostEverything() {
        assertEquals("linie 5/5, gałęzie 2/4, mutanty 1/5", quality(new pl.training.workshop.m2.s02_coverage.step1.RefundSuite()::run));
    }

    @Test
    void step2HasFullBranchCoverageAndStillMissesMutants() {
        assertEquals("linie 5/5, gałęzie 4/4, mutanty 2/5", quality(new pl.training.workshop.m2.s02_coverage.step2.RefundSuite()::run));
    }

    @Test
    void step3KillsEveryMutant() {
        assertEquals("linie 5/5, gałęzie 4/4, mutanty 5/5", quality(new pl.training.workshop.m2.s02_coverage.step3.RefundSuite()::run));
    }
}
