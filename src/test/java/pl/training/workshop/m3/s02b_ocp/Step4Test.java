package pl.training.workshop.m3.s02b_ocp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m3/s02b step4")
final class Step4Test extends CheckoutContractTest {
    @Override
    protected Checkout checkout() {
        return new pl.training.workshop.m3.s02b_ocp.step4.PaymentDesk();
    }

    /** Krok 4 dodaje metodę mobile: to nowa funkcja - osobny commit i osobne testy. */
    @Override
    protected List<String> methods() {
        return List.of("card", "transfer", "mobile");
    }

    @Test
    @DisplayName("mobile: bez opłaty, tylko PLN, referencja MOB-")
    void mobile() {
        assertEquals(new BigDecimal("0.00"), checkout().fee("mobile", new BigDecimal("50.00")));
        assertFalse(checkout().supports("mobile", Currency.getInstance("EUR")));
        assertEquals(new Receipt("Z9", "MOB-Z9", new BigDecimal("50.00")),
                checkout().pay("mobile", "Z9", new BigDecimal("50.00"), Currency.getInstance("PLN")));
    }
}
