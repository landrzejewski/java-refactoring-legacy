package pl.training.exercises.m7.ex04_free_shipping_rule;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m7/ex04 start")
final class StartTest extends FreeShippingContractTest {
    @Override
    protected CartView cart() {
        return new pl.training.exercises.m7.ex04_free_shipping_rule.start.CartPreview();
    }

    @Override
    protected CheckoutView checkout() {
        return new pl.training.exercises.m7.ex04_free_shipping_rule.start.CheckoutSummary();
    }

    @Override
    protected InvoiceView invoice() {
        return new pl.training.exercises.m7.ex04_free_shipping_rule.start.InvoiceDraft();
    }

    @Override
    protected String variantPackage() {
        return "pl.training.exercises.m7.ex04_free_shipping_rule.start";
    }
}
