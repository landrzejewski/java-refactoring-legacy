package pl.training.workshop.m3.s01c_yagni.step1;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Wtyczka metody płatności „na przyszłość”: BLIK, PayPal, raty… Od trzech lat jest jedna implementacja.
 * Kontekst jako {@code Map<String, Object>}, bo refleksja wymaga konstruktora bez argumentów.
 */
interface PaymentPlugin {
    String name();

    void init(Map<String, Object> context);

    String pay(String orderId, BigDecimal amount);
}
