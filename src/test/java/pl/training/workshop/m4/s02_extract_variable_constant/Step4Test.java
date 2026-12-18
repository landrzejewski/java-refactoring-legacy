package pl.training.workshop.m4.s02_extract_variable_constant;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m4.s02_extract_variable_constant.step4.OrderPricer;

@DisplayName("m4/s02 step4")
final class Step4Test extends PricingContractTest {
    @Override
    protected Pricing newPricer(QuoteNumbers numbers) {
        return new OrderPricer(numbers);
    }

    /**
     * Tylko od kroku 4: świadoma zmiana zachowania, nie refaktoryzacja. W start i krokach 1-3 to samo
     * wywołanie po cichu dopisałoby kraj do listy używanej przez wszystkie wyceny.
     */
    @Test
    @DisplayName("lista krajów VAT jest niemodyfikowalna - add rzuca UnsupportedOperationException")
    void euCountriesCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> OrderPricer.EU_COUNTRIES.add("NO"));
    }
}
