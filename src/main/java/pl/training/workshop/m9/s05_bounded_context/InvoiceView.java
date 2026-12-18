package pl.training.workshop.m9.s05_bounded_context;

import java.math.BigDecimal;
import java.util.List;

/** Faktura albo korekta: pozycje i sumy. Sumy są liczone z pozycji (VAT zaokrąglany w każdej pozycji osobno). */
public record InvoiceView(String kind, List<InvoiceLine> lines, BigDecimal net, BigDecimal vat, BigDecimal gross) {

    public static InvoiceView of(String kind, List<InvoiceLine> lines) {
        BigDecimal net = lines.stream().map(InvoiceLine::net).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal vat = lines.stream().map(InvoiceLine::vat).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new InvoiceView(kind, List.copyOf(lines), net, vat, net.add(vat));
    }
}
