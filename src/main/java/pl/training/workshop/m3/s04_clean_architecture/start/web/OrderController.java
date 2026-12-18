package pl.training.workshop.m3.s04_clean_architecture.start.web;

import java.math.BigDecimal;
import java.util.Map;

import pl.training.workshop.m3.s04_clean_architecture.Jdbc;
import pl.training.workshop.m3.s04_clean_architecture.OrderEndpoint;
import pl.training.workshop.m3.s04_clean_architecture.Smtp;

/**
 * Kontroler ze slajdu 3.4 „Wydzielenie przypadku użycia z kontrolera”: odczytuje żądanie, liczy cenę,
 * zapisuje wiersz i wysyła wiadomość. Regułę cenową da się sprawdzić tylko razem z bazą i pocztą.
 */
public class OrderController implements OrderEndpoint {
    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.23");

    private final Jdbc jdbc;
    private final Smtp smtp;

    public OrderController(Jdbc jdbc, Smtp smtp) {
        this.jdbc = jdbc;
        this.smtp = smtp;
    }

    @Override   // @PostMapping("/orders")
    public String create(Map<String, String> body) {
        BigDecimal total = new BigDecimal(body.get("amount")).multiply(VAT_FACTOR);  // reguła
        long id = jdbc.insert("INSERT INTO orders (email, total) VALUES (?, ?)", body.get("email"), total);
        smtp.send(body.get("email"), "Zamówienie " + id + " na kwotę " + total);
        return "201 " + id;
    }
}
