package pl.training.workshop.m6.s02_polymorphism.step3;

import java.math.BigDecimal;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/**
 * Hierarchia rodzajów członkostwa. Krok 3: próg darmowej dostawy dołącza do opłaty miesięcznej.
 * Każda reguła to osobny krok i osobny przebieg testów.
 */
public sealed interface Membership permits Basic, Plus, Business {
    String customerId();

    /** Tymczasowo, dla serwisów, które jeszcze sprawdzają rodzaj. Zniknie w ostatnim kroku. */
    MembershipType type();

    BigDecimal monthlyFee();

    BigDecimal freeShippingThreshold();
}
