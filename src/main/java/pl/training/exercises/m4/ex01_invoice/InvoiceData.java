package pl.training.exercises.m4.ex01_invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Dane faktury - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param items pozycje faktury; kategoria to "FOOD", "BOOK" albo dowolna inna (stawka podstawowa)
 */
public record InvoiceData(String number, String buyer, LocalDate issued, List<Item> items) {

    public record Item(String name, int quantity, BigDecimal unitPrice, String category) {
    }
}
