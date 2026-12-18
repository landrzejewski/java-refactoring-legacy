package pl.training.workshop.m3.s02e_dip;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m3.s02e_dip.step2.ordering.PaymentResult;
import pl.training.workshop.m3.s02e_dip.step2.ordering.PlaceOrder;

@DisplayName("m3/s02e step2")
final class Step2Test extends OrdersContractTest {
    @Override
    protected Orders shop(HttpTransport http) {
        return pl.training.workshop.m3.s02e_dip.step2.Shop.create(http);
    }

    @Override
    protected String variantPackage() {
        return "pl.training.workshop.m3.s02e_dip.step2";
    }

    @Override
    protected boolean rulesDependOnTechnicalDetail() {
        return false;
    }

    /** Dopiero po odwróceniu reguły da się przetestować bez HTTP: bramkę zastępuje lambda w języku reguł. */
    @Test
    @DisplayName("reguły zamówienia bez HTTP: bramka jako lambda")
    void rulesWithoutHttp() {
        PlaceOrder placeOrder = new PlaceOrder((customer, amount) -> new PaymentResult(false, null, "card expired"));
        assertEquals("Z1 REJECTED card expired", placeOrder.place("C1", new BigDecimal("10.00")));
    }
}
