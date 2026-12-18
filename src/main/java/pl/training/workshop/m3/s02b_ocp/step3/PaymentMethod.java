package pl.training.workshop.m3.s02b_ocp.step3;

import java.math.BigDecimal;
import java.util.Currency;

import pl.training.workshop.m3.s02b_ocp.Receipt;

/**
 * Metoda płatności jak na slajdzie „OCP: wybór osi zmian”. Kod jest zamknięty na nowe METODY (nowa klasa),
 * ale nie na nowe OPERACJE: dodanie {@code refund} zmieni ten interfejs i każdą implementację.
 */
interface PaymentMethod {
    BigDecimal fee(BigDecimal amount);

    boolean supports(Currency currency);

    /** Wołane tylko dla obsługiwanej waluty. */
    Receipt pay(String orderId, BigDecimal amount);
}
