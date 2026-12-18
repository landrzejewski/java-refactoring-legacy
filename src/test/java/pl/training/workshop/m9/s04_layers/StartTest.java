package pl.training.workshop.m9.s04_layers;

import org.junit.jupiter.api.DisplayName;

/** Start (i krok 1) nie ma podpakietów warstw: test architektury nie ma czego sprawdzać - warstw niewidocznych w pakietach nie da się pilnować. */
@DisplayName("m9/s04 start")
final class StartTest extends LayersContractTest {
    @Override
    protected OrderApi newApp() {
        return new pl.training.workshop.m9.s04_layers.start.OrderApp();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m9.s04_layers.start";
    }
}
