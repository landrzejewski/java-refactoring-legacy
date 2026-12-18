package pl.training.workshop.m2.s08_seams.step3;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Supplier;

import pl.training.workshop.m2.s08_seams.Sale;
import pl.training.workshop.m2.s08_seams.SalesReport;

/**
 * Krok 3: Introduce Instance Delegator - wysyłka przez {@link ReportSender}, podklasa testowa niepotrzebna.
 *
 * <p>Kod jest taki jak na slajdzie „Rozrywanie zależności”. Wszystkie trzy zależności przychodzą przez
 * konstruktor, a ostatnia metoda {@code protected} zniknęła - rozwiązanie przejściowe z kroku 1 zostało
 * zastąpione docelowym (slajd „Wprowadzanie szwu w kodzie bez testów”, punkt 4).
 */
public class DailySalesReport implements SalesReport {
    private final Supplier<SalesSource> db;
    private final Clock clock;
    private final ReportSender sender;

    /** Konstruktor produkcyjny, używany przez harmonogram zadań - nie zmieniaj sygnatury. */
    public DailySalesReport() {
        this(SalesDatabase::new, Clock.systemDefaultZone(), SmtpMailer::send);
    }

    /** Szwy: fabryka źródła sprzedaży, zegar i wysyłka podane z zewnątrz (testy, składanie aplikacji). */
    public DailySalesReport(Supplier<SalesSource> db, Clock clock, ReportSender sender) {
        this.db = db;
        this.clock = clock;
        this.sender = sender;
    }

    @Override
    public void send() {
        String report = format(db.get().salesOf(LocalDate.now(clock)));
        sender.send("zarzad@example.com", report);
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
