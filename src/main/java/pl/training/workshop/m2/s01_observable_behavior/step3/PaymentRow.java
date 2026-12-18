package pl.training.workshop.m2.s01_observable_behavior.step3;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Wiersz eksportu dla księgowości. Nagłówek CSV powstaje z NAZW PÓL przez refleksję, więc nazwa pola
 * jest tu częścią formatu danych, a nie szczegółem implementacji (slajd 2.1, „Granica między strukturą
 * a zachowaniem”). IDE uzna zmianę nazwy pola za bezpieczną - system księgowy już nie.
 */
class PaymentRow {
    final String orderId;
    final BigDecimal totalGross;

    PaymentRow(String orderId, BigDecimal totalGross) {
        this.orderId = orderId;
        this.totalGross = totalGross;
    }

    static String header() {
        return Arrays.stream(PaymentRow.class.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.joining(";"));
    }
}
