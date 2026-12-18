package pl.training.workshop.m6.s02_polymorphism.step2;

import java.math.BigDecimal;

import pl.training.workshop.m6.s02_polymorphism.MembershipType;

/**
 * Hierarchia rodzajów członkostwa. Krok 2: opłata miesięczna przeniesiona do typów (slajd 6.2, mechanika,
 * punkty 2-4). Metoda jest abstrakcyjna, więc nowy rodzaj bez opłaty się nie skompiluje.
 */
public sealed interface Membership permits Basic, Plus, Business {
    String customerId();

    /** Tymczasowo, dla serwisów, które jeszcze sprawdzają rodzaj. Zniknie w ostatnim kroku. */
    MembershipType type();

    BigDecimal monthlyFee();
}
