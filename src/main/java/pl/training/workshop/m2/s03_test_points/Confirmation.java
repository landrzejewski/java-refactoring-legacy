package pl.training.workshop.m2.s03_test_points;

import java.math.BigDecimal;

/** Wynik potwierdzenia: kwota do zapłaty i treść wysłanego maila. To jest miejsce testowania. Nie zmieniaj. */
public record Confirmation(String orderId, BigDecimal total, String mailBody) {
}
