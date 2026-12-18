package pl.training.exercises.m3.ex04_returns_use_case;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/ex04 start")
final class StartTest extends ReturnsContractTest {
    @Override
    protected ReturnsEndpoint compose(Jdbc jdbc, CourierHttp courier) {
        return pl.training.exercises.m3.ex04_returns_use_case.start.ReturnsApplication.compose(jdbc, courier);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m3.ex04_returns_use_case.start";
    }
}
