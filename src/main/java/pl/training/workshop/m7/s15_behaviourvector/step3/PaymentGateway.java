package pl.training.workshop.m7.s15_behaviourvector.step3;

import pl.training.workshop.shared.Money;

/**
 * Seam dla efektu ubocznego "obciążenie karty" (krok 3). W teście lambda zapisuje obciążenie
 * do tego samego dziennika co maile, więc widać kolejność efektów.
 */
@FunctionalInterface
public interface PaymentGateway {
    boolean charge(String card, Money amount);
}
