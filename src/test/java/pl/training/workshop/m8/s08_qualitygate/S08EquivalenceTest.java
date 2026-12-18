package pl.training.workshop.m8.s08_qualitygate;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import pl.training.workshop.support.Scene;

/** Brak fałszywych alarmów: czysty kod przechodzi każdą wersję bramki. */
final class S08EquivalenceTest {
    @TestFactory
    Stream<DynamicTest> cleanCodePassesEveryVersionOfTheGate() {
        return Scene.<GateInput, List<String>>variants()
                .variant("start", new pl.training.workshop.m8.s08_qualitygate.start.QualityGate()::evaluate)
                .variant("step1", new pl.training.workshop.m8.s08_qualitygate.step1.QualityGate()::evaluate)
                .variant("step2", new pl.training.workshop.m8.s08_qualitygate.step2.QualityGate()::evaluate)
                .variant("step3", new pl.training.workshop.m8.s08_qualitygate.step3.QualityGate()::evaluate)
                .variant("step4", new pl.training.workshop.m8.s08_qualitygate.step4.QualityGate()::evaluate)
                .expect("czysta próbka domeny", S08SolutionTest.CLEAN, List.of())
                .tests();
    }
}
