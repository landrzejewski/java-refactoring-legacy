package pl.training.workshop.m6.s02_polymorphism.step4;

import java.math.BigDecimal;

/**
 * Hierarchia rodzajów członkostwa. Krok 4: ostatnia reguła przeniesiona, a metoda {@code type()} usunięta,
 * bo nikt poza mapperem nie pyta już o rodzaj. Wiedza o rodzajach zostaje tylko tam, gdzie obiekty powstają.
 *
 * <p>Nowy rodzaj to nowy rekord: kompilator wskaże każdą regułę, której brakuje.
 */
public sealed interface Membership permits Basic, Plus, Business {
    String customerId();

    BigDecimal monthlyFee();

    BigDecimal freeShippingThreshold();

    int pointsMultiplier();
}
