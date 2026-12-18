package pl.training.exercises.m4.ex11_returns_sequence.start;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Opłacona pozycja zamówienia z licznikiem zwróconych sztuk. */
class OrderLine {
    String orderId;
    String email;
    String sku;
    int qty;
    BigDecimal price;
    LocalDate deliveredAt;
    int returned;
}
