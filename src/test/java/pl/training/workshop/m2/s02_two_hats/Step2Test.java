package pl.training.workshop.m2.s02_two_hats;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m2/s02 step2")
final class Step2Test extends TwoHatsContractTest {
    @Override
    protected Shipping newCalculator() {
        return new pl.training.workshop.m2.s02_two_hats.step2.ShippingCostCalculator();
    }

    /** Od kroku 2 sklep obsługuje paczkomaty: zmiana zachowania z własnym testem, nie refaktoryzacja. */
    @Override
    protected boolean supportsParcelLocker() {
        return true;
    }
}
