package pl.training.workshop.m1.s06_software_aging.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;

import pl.training.workshop.m1.s06_software_aging.ShippingCosts;

/**
 * Koszt dostawy po pięciu latach łatek. Pierwotnie: 14,99 zł, darmowa od 200 zł - i nic więcej.
 * Oś czasu łatek: README sceny.
 */
public class ShippingCostCalculator implements ShippingCosts {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
    }

    @Override
    public BigDecimal cost(String customerId, BigDecimal goods, String zip, LocalDate date, boolean fromMobileApp) {
        if (customerId.startsWith("B2B")) { // hurt
            return new BigDecimal("9.99");
        }
        BigDecimal threshold = fromMobileApp ? new BigDecimal("150") : new BigDecimal("200");
        BigDecimal cost = goods.compareTo(threshold) >= 0 ? new BigDecimal("0.00") : new BigDecimal("14.99");
        if (date.getMonthValue() == 12 && date.getDayOfMonth() <= 24) { // SWIETA
            cost = cost.add(new BigDecimal("5.00"));
        }
        if (zip.startsWith("72-6")) { // prom
            cost = cost.add(new BigDecimal("20.00"));
        }
        return cost;
    }

    @Override
    public BigDecimal estimate(BigDecimal goods, LocalDate date) {
        BigDecimal cost = goods.compareTo(new BigDecimal("200")) >= 0 ? new BigDecimal("0.00") : new BigDecimal("14.99");
        if (date.getMonth() == Month.DECEMBER && date.getDayOfMonth() < 25) {
            cost = cost.add(new BigDecimal("5.00"));
        }
        return cost;
    }
}
