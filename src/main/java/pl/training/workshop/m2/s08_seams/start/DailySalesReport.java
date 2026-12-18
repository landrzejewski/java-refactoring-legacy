package pl.training.workshop.m2.s08_seams.start;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m2.s08_seams.Sale;
import pl.training.workshop.m2.s08_seams.SalesReport;

/**
 * Start: dokładnie {@code send()} ze slajdu 2.8 („Separacja i obserwacja”).
 *
 * <p>Wymaga obu powodów rozrywania zależności (Feathers): separacji - bazy nie da się utworzyć w teście -
 * i obserwacji - wysłanego raportu test nie zobaczy. Do tego wynik zależy od dnia uruchomienia.
 * {@code new} i wywołanie statyczne to nie szwy (slajd „Szew i punkt aktywacji”).
 */
public class DailySalesReport implements SalesReport {

    /** Konstruktor produkcyjny, używany przez harmonogram zadań - nie zmieniaj sygnatury. */
    public DailySalesReport() {
    }

    @Override
    public void send() {
        SalesDatabase db = new SalesDatabase();               // połączenie z bazą produkcyjną
        LocalDate today = LocalDate.now();                    // zegar systemowy
        String report = format(db.salesOf(today));
        SmtpMailer.send("zarzad@example.com", report);        // wywołanie statyczne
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
