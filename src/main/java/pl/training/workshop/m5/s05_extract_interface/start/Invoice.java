package pl.training.workshop.m5.s05_extract_interface.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s05_extract_interface.InvoiceLine;
import pl.training.workshop.m5.s05_extract_interface.InvoiceOperations;
import pl.training.workshop.m5.s05_extract_interface.VatRate;

/**
 * Start: faktura zależy od całej klasy {@code Product}, choć używa trzech jej metod. Budowa pozycji jest
 * powtórzona w dwóch przeciążeniach {@code addItem}, a każdy nowy rodzaj pozycji (usługa montażu, opłata
 * za opakowanie) to kolejne przeciążenie i kolejna kopia.
 */
public class Invoice implements InvoiceOperations {
    private final String number;
    private final List<InvoiceLine> lines = new ArrayList<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Invoice(String number) {
        this.number = number;
    }

    public String number() {
        return number;
    }

    public void addItem(Product product) {
        BigDecimal gross = product.netPrice()
                .multiply(BigDecimal.ONE.add(product.vatRate().rate()))
                .setScale(2, RoundingMode.HALF_UP);
        lines.add(new InvoiceLine(product.name(), product.netPrice(), product.vatRate(), gross));
    }

    public void addItem(DeliveryCharge charge) {
        BigDecimal gross = charge.net()
                .multiply(BigDecimal.ONE.add(VatRate.STANDARD.rate()))
                .setScale(2, RoundingMode.HALF_UP);
        lines.add(new InvoiceLine("Dostawa: " + charge.carrier(), charge.net(), VatRate.STANDARD, gross));
    }

    @Override
    public List<InvoiceLine> lines() {
        return List.copyOf(lines);
    }

    @Override
    public BigDecimal totalNet() {
        return lines.stream().map(InvoiceLine::net).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public BigDecimal totalGross() {
        return lines.stream().map(InvoiceLine::gross).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
