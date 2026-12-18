package pl.training.workshop.m5.s05_extract_interface.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m5.s05_extract_interface.InvoiceLine;
import pl.training.workshop.m5.s05_extract_interface.InvoiceOperations;

/**
 * Krok 2: faktura zależy od roli {@link Billable}, a nie od klasy {@code Product}. Jedna metoda buduje pozycję.
 *
 * <p>Stare metody {@code addItem(Product)} i {@code addItem(DeliveryCharge)} zostają, bo zmiana typu parametru
 * zmienia deskryptor metody: klient skompilowany ze starą wersją dostałby {@code NoSuchMethodError}. Delegują do
 * nowej, więc trzy przeciążenia o spokrewnionych typach działają tak samo. Rzutowanie {@code (Billable)} jest
 * konieczne: bez niego {@code addItem(product)} wybrałoby samo siebie (najbardziej szczegółowe przeciążenie)
 * i skończyło się {@code StackOverflowError}.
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

    public void addItem(Billable item) {
        BigDecimal gross = item.netAmount()
                .multiply(BigDecimal.ONE.add(item.vatRate().rate()))
                .setScale(2, RoundingMode.HALF_UP);
        lines.add(new InvoiceLine(item.name(), item.netAmount(), item.vatRate(), gross));
    }

    /** @deprecated zostaje dla klientów skompilowanych ze starą wersją; użyj {@link #addItem(Billable)}. */
    @Deprecated
    public void addItem(Product product) {
        addItem((Billable) product);
    }

    /** @deprecated zostaje dla klientów skompilowanych ze starą wersją; użyj {@link #addItem(Billable)}. */
    @Deprecated
    public void addItem(DeliveryCharge charge) {
        addItem((Billable) charge);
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
