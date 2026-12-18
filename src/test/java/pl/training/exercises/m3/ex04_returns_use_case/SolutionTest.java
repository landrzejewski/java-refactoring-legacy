package pl.training.exercises.m3.ex04_returns_use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;
import pl.training.exercises.m3.ex04_returns_use_case.solution.core.RequestReturn;

@DisplayName("m3/ex04 solution")
final class SolutionTest extends ReturnsContractTest {
    @Override
    protected ReturnsEndpoint compose(Jdbc jdbc, CourierHttp courier) {
        return pl.training.exercises.m3.ex04_returns_use_case.solution.ReturnsApplication.compose(jdbc, courier);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex04_returns_use_case.solution";
    }

    @Test
    @DisplayName("przypadek użycia z adapterami w pamięci (test jako adapter)")
    void requestReturnInMemory() {
        RequestReturn requestReturn = new RequestReturn((order, refund) -> 3, (address, id) -> "PK-" + id);
        assertEquals(new RequestReturn.Result("R3", new BigDecimal("8.99"), "PK-R3"),
                requestReturn.request("Z1", new BigDecimal("9.99"), 1, true, "Długa 5"));
    }

    @Test
    @DisplayName("tylko korzeń kompozycji tworzy adaptery")
    void onlyCompositionRootCreatesAdapters() {
        List<String> creators = Sources.javaFiles(variantPackage()).stream()
                .filter(file -> Sources.read(file).matches("(?s).*new (Jdbc|Http)\\w+\\(.*"))
                .map(file -> file.getFileName().toString())
                .toList();
        assertEquals(List.of("ReturnsApplication.java"), creators);
    }
}
