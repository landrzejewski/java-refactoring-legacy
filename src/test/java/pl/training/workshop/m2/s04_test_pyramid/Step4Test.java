package pl.training.workshop.m2.s04_test_pyramid;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;

/**
 * Krok 4: z testów systemowych zostaje tylko okablowanie. Reguły ceny sprawdza {@code Step4PriceRulesTest},
 * format pliku {@code Step4CsvRepositoryTest}, a parsowanie i odpowiedzi {@code Step4ComponentTest}.
 */
@DisplayName("m2/s04 step4")
final class Step4Test extends ShopAppWiringTest {
    @Override
    protected ShopEndpoint newApp(Path dataDir) {
        return new pl.training.workshop.m2.s04_test_pyramid.step4.ShopApp(dataDir);
    }
}
