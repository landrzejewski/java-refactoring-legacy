package pl.training.workshop.m1.s06_software_aging.step2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.Optional;

import pl.training.workshop.m1.s06_software_aging.ShippingCosts;

/**
 * Koszt dostawy po pięciu latach łatek. Pierwotnie: 14,99 zł, darmowa od 200 zł - i nic więcej.
 *
 * <p>Krok 2: reguła B2B przeniesiona do {@link CustomerPricingPolicy} (Move Function).
 *
 * <p>Krok 1: każda łatka ma test charakteryzujący i komentarz z założeniem, które ją wywołało (Parnas:
 * zapisuj założenia). Kod bez zmian.
 */
public class ShippingCostCalculator implements ShippingCosts {
    private final CustomerPricingPolicy pricing = new CustomerPricingPolicy();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShippingCostCalculator() {
    }

    @Override
    public BigDecimal cost(String customerId, BigDecimal goods, String zip, LocalDate date, boolean fromMobileApp) {
        // Łatka 1 przeniesiona do właściciela. Ryczałt nadal omija WSZYSTKIE reguły poniżej - stąd return na początku.
        Optional<BigDecimal> flat = pricing.flatShipping(customerId);
        if (flat.isPresent()) {
            return flat.get();
        }
        // Łatka 4 (2021, zespół aplikacji): promocja „darmowa dostawa od 150 zł w aplikacji” jako parametr-flaga.
        // Test: mobileAppThresholdIs150.
        BigDecimal threshold = fromMobileApp ? new BigDecimal("150") : new BigDecimal("200");
        BigDecimal cost = goods.compareTo(threshold) >= 0 ? new BigDecimal("0.00") : new BigDecimal("14.99");
        // Łatka 2 (2020, marketing): dopłata świąteczna 1-24 grudnia, także przy darmowej dostawie.
        // Testy: holidaySurchargeFromDecember1To24, holidaySurchargeEvenWhenShippingIsFree.
        if (date.getMonthValue() == 12 && date.getDayOfMonth() <= 24) {
            cost = cost.add(new BigDecimal("5.00"));
        }
        // Łatka 5 (2022, obsługa klienta): Świnoujście (72-6xx) - przeprawa promowa przewoźnika, +20 zł zawsze.
        // Test: ferrySurchargeForSwinoujscie.
        if (zip.startsWith("72-6")) {
            cost = cost.add(new BigDecimal("20.00"));
        }
        return cost;
    }

    @Override
    public BigDecimal estimate(BigDecimal goods, LocalDate date) {
        // Łatka 3 (2020, zespół koszyka): KOPIA dopłaty świątecznej z cost(), zapisana inaczej (< 25).
        // Zespół nie miał testów cost(), więc skopiował regułę zamiast jej użyć. Próg 150 z łatki 4 tu nie trafił.
        // Testy: estimateMatchesCostForOrdinaryCustomer, estimateIgnoresMobileThreshold.
        BigDecimal cost = goods.compareTo(new BigDecimal("200")) >= 0 ? new BigDecimal("0.00") : new BigDecimal("14.99");
        if (date.getMonth() == Month.DECEMBER && date.getDayOfMonth() < 25) {
            cost = cost.add(new BigDecimal("5.00"));
        }
        return cost;
    }
}
