package pl.training.workshop.m2.s04_test_pyramid;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s04 step3")
final class Step3Test extends ShopAppSystemTest {
    @Override
    protected ShopEndpoint newApp(Path dataDir) {
        return new pl.training.workshop.m2.s04_test_pyramid.step3.ShopApp(dataDir);
    }
}
