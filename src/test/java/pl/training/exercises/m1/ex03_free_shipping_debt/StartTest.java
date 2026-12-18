package pl.training.exercises.m1.ex03_free_shipping_debt;

import org.junit.jupiter.api.DisplayName;

import pl.training.workshop.m1.s03_debt_register.register.DebtItem;

@DisplayName("m1/ex03 start")
final class StartTest extends FreeShippingContractTest {
    @Override
    protected ShippingBanner banner() {
        return new pl.training.exercises.m1.ex03_free_shipping_debt.start.CartBanner();
    }

    @Override
    protected ShippingCost checkout() {
        return new pl.training.exercises.m1.ex03_free_shipping_debt.start.CheckoutShipping();
    }

    @Override
    protected DebtItem debtItem() {
        return pl.training.exercises.m1.ex03_free_shipping_debt.start.FreeShippingDebt.item();
    }
}
