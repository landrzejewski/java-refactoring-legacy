package pl.training.workshop.m2.s04_test_pyramid;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s04 step2")
final class Step2Test extends ShopAppSystemTest {
    @Override
    protected ShopEndpoint newApp(Path dataDir) {
        return new pl.training.workshop.m2.s04_test_pyramid.step2.ShopApp(dataDir);
    }
}
