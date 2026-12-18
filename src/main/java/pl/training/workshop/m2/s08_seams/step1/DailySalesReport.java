package pl.training.workshop.m2.s08_seams.step1;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m2.s08_seams.Sale;
import pl.training.workshop.m2.s08_seams.SalesReport;

/**
 * Krok 1: Extract and Override Call - każde kłopotliwe wywołanie trafia do metody {@code protected}.
 *
 * <p>To najmniejszy szew, jaki da się wprowadzić bez testu: IDE wyodrębnia metodę, sygnatury publiczne się
 * nie zmieniają. Punktem aktywacji jest podklasa testowa, która nadpisuje trzy metody. To rozwiązanie
 * PRZEJŚCIOWE (slajd „Wprowadzanie szwu w kodzie bez testów”, punkt 4) - kroki 2 i 3 je zastępują.
 *
 * <p>Wyodrębniony jest cały odczyt ({@code new SalesDatabase().salesOf(day)}), a nie samo {@code new}:
 * podklasa {@code SalesDatabase} nie powstanie w teście, bo jej konstruktor zgłasza wyjątek.
 */
public class DailySalesReport implements SalesReport {

    /** Konstruktor produkcyjny, używany przez harmonogram zadań - nie zmieniaj sygnatury. */
    public DailySalesReport() {
    }

    @Override
    public void send() {
        String report = format(loadSales(today()));
        deliver("zarzad@example.com", report);
    }

    /** Szew: test nadpisuje odczyt sprzedaży. Nowa baza przy każdym wywołaniu - jak w start. */
    protected List<Sale> loadSales(LocalDate day) {
        return new SalesDatabase().salesOf(day);
    }

    /** Szew: test nadpisuje zegar. */
    protected LocalDate today() {
        return LocalDate.now();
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
