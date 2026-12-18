package pl.training.workshop.m9.s09_modular_monolith.step2.reporting;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyDb;

/** Raport dnia: zna kolumny i kody statusów tabeli zamówień oraz kolumnę stanu w tabeli produktów. */
public class ReportService {
    private final Clock clock;

    public ReportService(Clock clock) {
        this.clock = clock;
    }

    public String dailyReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT ").append(LocalDateTime.now(clock).format(DateTimeFormatter.ISO_LOCAL_DATE)).append("\n");
        double paid = 0;
        int count = 0;
        for (Object[] o : LegacyDb.ORDERS.values()) {
            if (((LocalDateTime) o[8]).toLocalDate().equals(LocalDateTime.now(clock).toLocalDate())) {
                count++;
                if ((int) o[5] == 1 || (int) o[5] == 2) {
                    paid += (double) o[4];
                }
                String s = (int) o[5] == 0 ? "NOWE" : (int) o[5] == 1 ? "OPLACONE" : (int) o[5] == 2 ? "WYSLANE" : "ANULOWANE";
                sb.append(o[0]).append(";").append(o[1]).append(";").append(s).append(";")
                        .append(String.format(Locale.ROOT, "%.2f", (double) o[4])).append("\n");
            }
        }
        sb.append("zamowien: ").append(count).append(", oplacone: ")
                .append(String.format(Locale.ROOT, "%.2f", paid)).append("\n");
        List<String> low = new ArrayList<>();
        for (Object[] p : LegacyDb.PRODUCTS.values()) {
            if ((int) p[4] < 3) {
                low.add(p[0] + "=" + p[4]);
            }
        }
        sb.append("niski stan: ").append(String.join(", ", low)).append("\n");
        return sb.toString();
    }
}
