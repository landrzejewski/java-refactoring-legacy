package pl.training.workshop.m5.s02_push_down.step3;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.workshop.m5.s02_push_down.Perishable;
import pl.training.workshop.m5.s02_push_down.ProductView;

/**
 * Klasa bazowa produktu.
 *
 * <p>Krok 2: gwarancja przeniesiona w dół do {@code Electronics} (Push Down Field i Push Down Method). Data
 * przydatności jest tu jeszcze obiecywana każdemu produktowi.
 */
public abstract class Product implements ProductView, Perishable {
    private final String name;
    private final BigDecimal price;
    private LocalDate expiryDate; // null poza żywnością

    protected Product(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public BigDecimal price() {
        return price;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    @Override
    public LocalDate expiryDate() {
        return expiryDate;
    }

    @Override
    public boolean isExpired(LocalDate today) {
        return expiryDate != null && today.isAfter(expiryDate);
    }
}
