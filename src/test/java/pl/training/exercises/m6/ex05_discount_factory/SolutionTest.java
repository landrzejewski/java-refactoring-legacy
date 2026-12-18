package pl.training.exercises.m6.ex05_discount_factory;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/ex05 solution")
final class SolutionTest extends PricingContractTest {
    private static final String SOLUTION = "src/main/java/pl/training/exercises/m6/ex05_discount_factory/solution/";

    @Override
    protected Pricing newPricing() {
        return new pl.training.exercises.m6.ex05_discount_factory.solution.PricingModule();
    }

    @Test
    @DisplayName("klasy konkretne rabatów klienta są widoczne tylko w pakiecie discount")
    void concreteDiscountsAreHidden() {
        assertFalse(Sources.read(Path.of(SOLUTION + "discount/LoyaltyDiscount.java")).contains("public record"));
        assertFalse(Sources.read(Path.of(SOLUTION + "discount/NoDiscount.java")).contains("public record"));
    }

    @Test
    @DisplayName("klienci nie znają klas konkretnych ani konstruktora rabatu z flagą")
    void clientsUseFactoryAndCreationMethods() {
        for (String client : new String[] {"CartService.java", "OfferService.java"}) {
            String source = Sources.read(Path.of(SOLUTION + client));
            assertFalse(source.contains("LoyaltyDiscount"), client);
            assertFalse(source.contains("NoDiscount"), client);
            assertFalse(source.contains("new Discount("), client);
        }
    }
}
