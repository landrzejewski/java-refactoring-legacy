package pl.training.exercises.m6.ex03_return_reason_type.solution;

import java.util.List;

/** Raport dla działu jakości. Dział jakości importuje kolumnę {@code reason} jako kody DMG, WRG, NLN. */
public class ReturnCsvExport {
    public String export(List<ReturnItem> items) {
        StringBuilder csv = new StringBuilder("id;reason;label\n");
        for (ReturnItem item : items) {
            csv.append(item.getId()).append(';')
                    .append(item.reason().code()).append(';')
                    .append(item.reason().label()).append('\n');
        }
        return csv.toString();
    }
}
