package pl.training.exercises.m6.ex02_carrier_polymorphism;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/ex02 solution")
final class SolutionTest extends CarrierContractTest {
    @Override
    protected CarrierCatalog newCatalog() {
        return new pl.training.exercises.m6.ex02_carrier_polymorphism.solution.CarrierModule();
    }

    @Test
    @DisplayName("rodzaj przewoźnika zna tylko mapper")
    void onlyTheMapperKnowsCarrierTypes() {
        List<String> files = Sources.javaFiles("pl.training.exercises.m6.ex02_carrier_polymorphism.solution").stream()
                .filter(file -> Sources.read(file).contains("CarrierType"))
                .map(Path::getFileName)
                .map(Path::toString)
                .toList();
        assertEquals(List.of("CarrierMapper.java"), files);
    }
}
