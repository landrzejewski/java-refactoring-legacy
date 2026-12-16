package pl.training.workshop.m9.s06_modularmonolith;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Każdy krok podziału monolitu daje dokładnie ten sam zapis dnia co stary system. */
final class S06GoldenMasterTest {
    @TestFactory
    Stream<DynamicTest> everyStepKeepsTheApprovedBehaviour() throws IOException {
        return Scene.<String, String>variants()
                .variant("start", day -> S06Script.run(new pl.training.workshop.m9.s06_modularmonolith.start.Driver()))
                .variant("step1", day -> S06Script.run(new pl.training.workshop.m9.s06_modularmonolith.step1.Driver()))
                .variant("step2", day -> S06Script.run(new pl.training.workshop.m9.s06_modularmonolith.step2.Driver()))
                .variant("step3", day -> S06Script.run(new pl.training.workshop.m9.s06_modularmonolith.step3.Driver()))
                .variant("step4", day -> S06Script.run(new pl.training.workshop.m9.s06_modularmonolith.step4.Driver()))
                .expect("jeden dzień kina", "2026-03-09/10", approved())
                .tests();
    }

    private static String approved() throws IOException {
        try (InputStream file = S06GoldenMasterTest.class
                .getResourceAsStream("/workshop/cinema-manager.approved.txt")) {
            return new String(file.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
