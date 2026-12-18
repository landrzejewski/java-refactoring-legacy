package pl.training.workshop.m4.s01_rename.step2;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import pl.training.workshop.m4.s01_rename.Sale;

/**
 * Krok 2: Rename metody calc2 na revenueCsv ze starą nazwą jako przestarzałym delegatem
 * (wariant migracyjny Change Function Declaration ze slajdu 4.4).
 *
 * <p>Co się zmieniło: treść metody ma teraz nazwę revenueCsv, a calc2 tylko ją wywołuje i ma
 * {@code @Deprecated}. Zwykły Rename w IDE poprawiłby wywołania w Javie, ale nie tekst
 * "report.method=calc2" w ReportJob, i zadanie nocne skończyłoby się NoSuchMethodException.
 *
 * <p>Koszt: delegat, który wygląda na nieużywany, bo woła go tylko refleksja. Usunąć go wolno dopiero
 * wtedy, gdy żaden serwer nie ma starej nazwy w konfiguracji. Bez zmian: treść CSV
 * i komponenty t, n, d (krok 3).
 */
public final class SalesReport {
    /** Wiersz raportu. Nazwy komponentów trafiają do nagłówka CSV. */
    public record Line(String t, int n, BigDecimal d) {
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
                        previous.n() + sale.tickets(), previous.d().add(sale.amount())));
            }
        }
        StringBuilder csv = new StringBuilder(header()).append('\n');
        for (Line line : linesByTitle.values()) {
            csv.append(row(line)).append('\n');
        }
        return csv.toString();
    }

    private static String header() {
        // pierwszy wiersz pliku dla dystrybutora powstaje z nazw komponentów rekordu Line
        return Arrays.stream(Line.class.getRecordComponents())
                .map(RecordComponent::getName)
                .collect(Collectors.joining(";"));
    }

    private static String row(Line line) {
        List<String> values = new ArrayList<>();
        for (RecordComponent component : Line.class.getRecordComponents()) {
            try {
                values.add(String.valueOf(component.getAccessor().invoke(line)));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        return String.join(";", values);
    }
}
