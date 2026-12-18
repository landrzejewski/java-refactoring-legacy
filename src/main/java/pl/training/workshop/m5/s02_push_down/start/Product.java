package pl.training.workshop.m5.s02_push_down.start;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.workshop.m5.s02_push_down.Perishable;
import pl.training.workshop.m5.s02_push_down.ProductView;
import pl.training.workshop.m5.s02_push_down.WarrantyInfo;

/**
 * Start: klasa bazowa obiecuje gwarancję i datę przydatności KAŻDEMU produktowi. Gwarancja ma sens tylko dla
 * elektroniki, data przydatności tylko dla żywności - u reszty pole jest puste, a karta podarunkowa odrzuca
 * {@code setWarrantyMonths} wyjątkiem (odrzucony spadek, Refused Bequest).
 */
public abstract class Product implements ProductView, WarrantyInfo, Perishable {
    private final String name;
    private final BigDecimal price;
    private int warrantyMonths;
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

    public void setWarrantyMonths(int months) {
        this.warrantyMonths = months;
    }

    @Override
    public int warrantyMonths() {
        return warrantyMonths;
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
