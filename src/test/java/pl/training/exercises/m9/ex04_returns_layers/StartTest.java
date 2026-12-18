package pl.training.exercises.m9.ex04_returns_layers;

import org.junit.jupiter.api.DisplayName;

/**
 * Start nie ma podpakietów warstw, więc test warstw na razie nie ma czego sprawdzać. Gdy utworzysz
 * {@code returns/domain} i przeniesiesz tam encję razem z wywołaniem DAO, test pokaże
 * {@code domain -> infrastructure}: zapisz to w {@link #knownViolations()} i usuń po odwróceniu zależności.
 */
@DisplayName("m9/ex04 start")
final class StartTest extends ReturnsLayersContractTest {
    @Override
    protected ReturnsApi newApp() {
        return new pl.training.exercises.m9.ex04_returns_layers.start.ReturnsApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m9.ex04_returns_layers.start";
    }
}
