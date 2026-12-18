package pl.training.workshop.m5.s02_push_down.step4;

import java.math.BigDecimal;
import java.time.LocalDate;

import pl.training.workshop.m5.s02_push_down.Perishable;

/** Żywność. Krok 4: tylko ona ma datę przydatności - pole i metody przeniesione w dół z {@code Product}. */
public class FoodProduct extends Product implements Perishable {
    private LocalDate expiryDate;

    public FoodProduct(String name, BigDecimal price) {
        super(name, price);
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
        return expiryDate != null && today.isAfter(expiryDate); // skopiowane bez zmian, łącznie z granicą
    }
}
