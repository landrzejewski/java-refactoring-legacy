package pl.training.workshop.m6.s05_factory.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m6.s05_factory.InvoiceDocument;
import pl.training.workshop.m6.s05_factory.OrderLine;

/** Faktura. Konstruktor z siedmioma argumentami, w tym dwoma {@code boolean}, których kolejności nie widać. */
public class Invoice implements InvoiceDocument {
    private final String number;
    private final LocalDate issued;
    private final LocalDate due;
    private final BigDecimal taxRate;
    private final List<OrderLine> lines;
    private final boolean proforma;
    private final boolean paid;

    public Invoice(String number, LocalDate issued, LocalDate due, BigDecimal taxRate, List<OrderLine> lines,
                   boolean proforma, boolean paid) {
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("invoice without lines");
        }
        this.number = number;
        this.issued = issued;
        this.due = due;
        this.taxRate = taxRate;
        this.lines = List.copyOf(lines);
        this.proforma = proforma;
        this.paid = paid;
    }

    @Override
    public String number() {
        return number;
    }

    @Override
    public LocalDate issued() {
        return issued;
    }

    @Override
    public LocalDate due() {
        return due;
    }

    @Override
    public BigDecimal taxRate() {
        return taxRate;
    }

    @Override
    public boolean proforma() {
        return proforma;
    }

    @Override
    public boolean paid() {
        return paid;
    }

    @Override
    public BigDecimal gross() {
        BigDecimal net = lines.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return net.add(net.multiply(taxRate)).setScale(2, RoundingMode.HALF_UP);
    }
}
