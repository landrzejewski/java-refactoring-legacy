package pl.training.workshop.m5.s10_compatibility_bridge.step2;

import java.math.BigDecimal;

import pl.training.workshop.m5.s10_compatibility_bridge.Order;

/**
 * Krok 2: interfejs generyczny. Po wymazaniu typów metoda ma postać {@code apply(Order)}, więc klasa
 * implementująca {@code DiscountRule<WholesaleOrder>} dostaje od kompilatora syntetyczną metodę pomostową
 * {@code apply(Order)}, która rzutuje argument i woła {@code apply(WholesaleOrder)}. Rejestr od kroku 1 nie
 * czyta metod refleksją, więc dodatkowa metoda w pliku klasy niczego nie psuje.
 */
public interface DiscountRule<T extends Order> {
    Class<T> supportedType();

    BigDecimal apply(T order);
}
