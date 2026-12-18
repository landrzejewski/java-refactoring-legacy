package pl.training.exercises.m2.ex06_shipping_fee_mutants;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m2.ex06_shipping_fee_mutants.ShippingFeeCases.FeeCase;

/** Wszystkie przypadki (startowe i pełne) muszą przechodzić na start i na rozwiązaniu. */
abstract class ShippingFeeContractTest {
    protected abstract ShippingFees newPolicy();

    private void check(Iterable<FeeCase> cases) {
        ShippingFees policy = newPolicy();
        for (FeeCase c : cases) {
            assertEquals(c.expectedFee(), policy.fee(c.value(), c.weightKg()), c.name());
        }
    }

    @Test
    @DisplayName("przypadki startowe")
    void starterCases() {
        check(ShippingFeeCases.STARTER);
    }

    @Test
    @DisplayName("przypadki pełne: obie strony progu 200.00 i progów 5 kg i 20 kg")
    void fullCases() {
        check(ShippingFeeCases.FULL);
    }
}
