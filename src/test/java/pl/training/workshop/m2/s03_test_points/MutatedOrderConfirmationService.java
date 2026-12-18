package pl.training.workshop.m2.s03_test_points;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Ręcznie zrobiony mutant start: jedna zmiana, {@code >} na {@code >=} w progu darmowej dostawy (slajd 2.3,
 * „Znaczenie przechodzących testów”). Reszta kodu jak w start, ale bez maila - nie jest tu potrzebny.
 */
final class MutatedOrderConfirmationService implements OrderConfirmations {
    private final VatRates rates;

    MutatedOrderConfirmationService(VatRates rates) {
        this.rates = rates;
    }

    @Override
    public Confirmation confirm(CustomerOrder order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.items()) {
            BigDecimal net = item.unitNet().multiply(BigDecimal.valueOf(item.quantity()));
            BigDecimal rate = rates.rateFor(item.category());
            total = total.add(rate.signum() == 0 ? net
                    : net.multiply(BigDecimal.ONE.add(rate)).setScale(2, RoundingMode.HALF_UP));
        }
        if (total.compareTo(new BigDecimal("200.00")) >= 0) { // MUTANT: było >
            return new Confirmation(order.id(), total, "");
        }
        return new Confirmation(order.id(), total.add(new BigDecimal("14.99")), "");
    }
}
