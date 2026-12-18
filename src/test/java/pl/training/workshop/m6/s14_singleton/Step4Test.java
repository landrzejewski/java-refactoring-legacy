package pl.training.workshop.m6.s14_singleton;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

@DisplayName("m6/s14 step4")
final class Step4Test extends ShopServicesContractTest {
    @Override
    protected ShopServices newShop() {
        return new pl.training.workshop.m6.s14_singleton.step4.ShopAssembly();
    }

    @Override
    protected GrossPrices priceCalculatorWith(TaxRates rates) {
        return new pl.training.workshop.m6.s14_singleton.step4.PriceCalculator(rates);
    }

    @Override
    protected boolean sharesGlobalRegistry() {
        return false;
    }

    /** Struktura po kroku 4: globalny punkt dostępu zniknął ze wszystkich klas wariantu. */
    @Test
    @DisplayName("żadna klasa kroku 4 nie zawiera getInstance()")
    void noGlobalAccessPointLeft() {
        List<String> offenders = Sources.javaFiles("pl.training.workshop.m6.s14_singleton.step4").stream()
                .filter(file -> Sources.read(file).contains("getInstance"))
                .map(file -> file.getFileName().toString())
                .toList();
        assertEquals(List.of(), offenders);
    }
}
