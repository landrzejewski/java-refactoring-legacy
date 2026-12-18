package pl.training.workshop.m1.s06_software_aging;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Kontrakt sceny: koszt dostawy w kasie i szacunek w podglądzie koszyka. Nie zmieniaj go. */
public interface ShippingCosts {
    BigDecimal cost(String customerId, BigDecimal goods, String zip, LocalDate date, boolean fromMobileApp);

    BigDecimal estimate(BigDecimal goods, LocalDate date);
}
