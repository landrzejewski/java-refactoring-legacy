package pl.training.workshop.m4.s01_rename.step3;

import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Properties;

import pl.training.workshop.m4.s01_rename.Sale;

/**
 * Nocne zadanie raportu. W scenie gra rolę klienta spoza Javy: nazwę metody bierze z konfiguracji
 * (report.method=calc2) i wywołuje ją refleksją. Dla IDE to tylko tekst, więc Find Usages tego
 * użycia nie pokaże, a Rename go nie poprawi.
 *
 * <p>W produkcji CONFIG to plik report.properties na serwerze, poza repozytorium. Dlatego ta klasa
 * jest taka sama w start i we wszystkich krokach: zmiana nazwy w kodzie nie może zakładać,
 * że poprawimy ją w tym samym commicie.
 */
public final class ReportJob {
    static final String CONFIG = """
            report.method=calc2
            report.onlineOnly=true
            """;

    private final SalesReport report = new SalesReport();

    public String run(List<Sale> sales) {
        Properties config = new Properties();
        try {
            config.load(new StringReader(CONFIG));
            // nazwa metody pochodzi z tekstu: kompilator i IDE jej nie sprawdzają
            Method method = SalesReport.class.getMethod(
                    config.getProperty("report.method"), List.class, boolean.class);
            boolean onlineOnly = Boolean.parseBoolean(config.getProperty("report.onlineOnly"));
            return (String) method.invoke(report, sales, onlineOnly);
        } catch (IOException | ReflectiveOperationException e) {
            throw new IllegalStateException("Zadanie raportu nie działa: " + e, e);
        }
    }
}
