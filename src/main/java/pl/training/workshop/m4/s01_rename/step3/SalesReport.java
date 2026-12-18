package pl.training.workshop.m4.s01_rename.step3;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import pl.training.workshop.m4.s01_rename.Sale;

/**
 * Krok 3: Rename komponentów wiersza t, n, d na title, tickets, revenue, ale dopiero po odcięciu
 * formatu CSV od nazw w Javie.
 *
 * <p>Co się zmieniło: nagłówek nie jest już liczony refleksją z nazw komponentów, tylko jest jawną
 * stałą CSV_HEADER, a row() skleja wiersz jawnie. Dopiero po tym ruchu Rename komponentów niczego
 * nie zmienia w pliku dla dystrybutora. Bez odcięcia nagłówek zmieniłby się na title;n;d.
 *
 * <p>Bez zmian: cały CSV (także nagłówek t;n;d) i delegat calc2.
 * Koszt: nową kolumnę trzeba dopisać w dwóch miejscach (CSV_HEADER i row), bo refleksja nie zrobi
 * tego za nas. To świadomy wybór: format pliku zmienia się tylko jawną decyzją.
 */
public final class SalesReport {
    /** Nagłówek uzgodniony z dystrybutorem - kontrakt zewnętrzny, NIE nazwy pól w Javie. */
    static final String CSV_HEADER = "t;n;d";

    public record Line(String title, int tickets, BigDecimal revenue) {
    }

    /**
     * Stara nazwa z konfiguracji report.properties (report.method=calc2).
     * Usunąć dopiero, gdy żaden serwer nie ma jej w konfiguracji.
     */
    @Deprecated
    public String calc2(List<Sale> sales, boolean onlineOnly) {
        return revenueCsv(sales, onlineOnly);
    }

    public String revenueCsv(List<Sale> sales, boolean onlineOnly) {
        Map<String, Line> linesByTitle = new TreeMap<>();
        for (Sale sale : sales) {
            if (onlineOnly && !sale.online()) {
                continue;
            }
            Line previous = linesByTitle.get(sale.title());
            if (previous == null) {
                linesByTitle.put(sale.title(), new Line(sale.title(), sale.tickets(), sale.amount()));
            } else {
                linesByTitle.put(sale.title(), new Line(sale.title(),
                        previous.tickets() + sale.tickets(), previous.revenue().add(sale.amount())));
            }
        }
        StringBuilder csv = new StringBuilder(CSV_HEADER).append('\n');
        for (Line line : linesByTitle.values()) {
            csv.append(row(line)).append('\n');
        }
        return csv.toString();
    }

    private static String row(Line line) {
        return line.title() + ";" + line.tickets() + ";" + line.revenue();
    }
}
