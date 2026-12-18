package pl.training.exercises.m4.ex11_returns_sequence;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Kontrakt ćwiczenia: dział zwrotów. Nie zmieniaj. */
public interface ReturnsDesk {
    void addOrderLine(String orderId, String customerEmail, String sku, int quantity, BigDecimal paidUnitPrice,
            LocalDate deliveredAt);

    void addStock(String sku, int stock);

    /** Zwraca numer zwrotu {@code ZWR-n}. Błędy zgłasza wyjątkiem. Powód {@code "WADA"} to reklamacja. */
    String processReturn(String orderId, String sku, int quantity, String reason, LocalDate today);

    int stockOf(String sku);
}
