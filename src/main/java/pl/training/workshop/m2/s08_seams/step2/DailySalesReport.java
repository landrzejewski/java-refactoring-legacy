package pl.training.workshop.m2.s08_seams.step2;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

import pl.training.workshop.m2.s08_seams.Sale;
import pl.training.workshop.m2.s08_seams.SalesReport;

/**
 * Krok 2: Parameterize Constructor i Extract Interface - baza i zegar przychodzą z zewnątrz.
 *
 * <p>Konstruktor bezargumentowy zostaje i przekazuje implementacje produkcyjne, więc harmonogram zadań
 * i zachowanie produkcyjne się nie zmieniają. Klasa dostaje FABRYKĘ bazy ({@link Supplier}), a nie gotową
 * bazę: połączenie nadal powstaje przy każdym {@code send()}, jak w start. Przejściowe {@code loadSales}
 * i {@code today} znikają; {@code deliver} zostaje do kroku 3.
 */
public class DailySalesReport implements SalesReport {
    private final Supplier<SalesSource> db;
    private final Clock clock;

    /** Konstruktor produkcyjny, używany przez harmonogram zadań - nie zmieniaj sygnatury. */
    public DailySalesReport() {
        this(SalesDatabase::new, Clock.systemDefaultZone());
    }

    /** Szew: fabryka źródła sprzedaży i zegar podane z zewnątrz (testy, składanie aplikacji). */
    public DailySalesReport(Supplier<SalesSource> db, Clock clock) {
        this.db = db;
        this.clock = clock;
    }

    @Override
    public void send() {
        String report = format(db.get().salesOf(LocalDate.now(clock)));
        deliver("zarzad@example.com", report);
    }

    /** Szew: test nadpisuje wysyłkę i obserwuje raport. */
    protected void deliver(String to, String report) {
        SmtpMailer.send(to, report);
    }

    private String format(List<Sale> sales) {
        BigDecimal total = BigDecimal.ZERO;
        StringBuilder lines = new StringBuilder();
        for (Sale sale : sales) {
            lines.append("- ").append(sale.product()).append(": ").append(sale.amount().toPlainString()).append('\n');
            total = total.add(sale.amount());
        }
        return "Sprzedaz: " + sales.size() + " transakcji, razem " + total.toPlainString() + " zl\n" + lines;
    }
}
