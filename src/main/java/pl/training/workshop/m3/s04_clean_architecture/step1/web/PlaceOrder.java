package pl.training.workshop.m3.s04_clean_architecture.step1.web;

import java.math.BigDecimal;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;

/**
 * Krok 1: przypadek użycia „złóż zamówienie” - reguła cenowa i kolejność kroków. Nie zna HTTP, ale wciąż
 * woła bazę i pocztę wprost.
 */
public class PlaceOrder {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.23");

    private final Jdbc jdbc;
    private final Smtp smtp;

    public PlaceOrder(Jdbc jdbc, Smtp smtp) {
        this.jdbc = jdbc;
        this.smtp = smtp;
    }

    public long place(String email, BigDecimal amount) {
        BigDecimal total = amount.multiply(VAT_FACTOR);
        long id = jdbc.insert("INSERT INTO orders (email, total) VALUES (?, ?)", email, total);
        smtp.send(email, "Zamówienie " + id + " na kwotę " + total);
        return id;
    }
}
