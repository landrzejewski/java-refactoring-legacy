package pl.training.workshop.m7.s01_break_dependencies;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Połączenie z bazą sklepu. Wspólny typ wszystkich wariantów sceny - nie zmieniaj.
 *
 * <p>Adres produkcyjny ({@code jdbc:...}) wymaga sieci produkcyjnej, więc na laptopie i w CI konstruktor
 * rzuca wyjątek - tak jak prawdziwy sterownik bez dostępu do serwera. Adres {@code mem:...} to baza
 * w pamięci dla testów. Połączenie po {@link #close()} jest martwe: każde zapytanie rzuca wyjątek.
 */
public class ShopDatabase implements AutoCloseable {
    private final String url;
    private final List<Invoice> invoices = new ArrayList<>();
    private boolean closed;

    public ShopDatabase(String url) {
        if (!url.startsWith("mem:")) {
            throw new IllegalStateException("cannot connect to " + url + " (no production network here)");
        }
        this.url = url;
    }

    /** Dane testowe: dopisuje fakturę do bazy w pamięci. */
    public ShopDatabase insert(Invoice invoice) {
        requireOpen();
        invoices.add(invoice);
        return this;
    }

    /** Faktury po terminie: termin płatności jest wcześniejszy niż {@code today}. Termin dziś to jeszcze nie zaległość. */
    public List<Invoice> overdueInvoices(LocalDate today) {
        requireOpen();
        return invoices.stream().filter(invoice -> invoice.dueDate().isBefore(today)).toList();
    }

    public boolean isClosed() {
        return closed;
    }

    @Override
    public void close() {
        closed = true;
    }

    private void requireOpen() {
        if (closed) {
            throw new IllegalStateException("connection to " + url + " is closed");
        }
    }
}
