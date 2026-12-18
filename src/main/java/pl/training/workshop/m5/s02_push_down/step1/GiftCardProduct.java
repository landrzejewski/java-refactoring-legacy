package pl.training.workshop.m5.s02_push_down.step1;

import java.math.BigDecimal;

/** Karta podarunkowa. Nie ma gwarancji ani daty przydatności, ale dziedziczy obie. */
public class GiftCardProduct extends Product {
    public GiftCardProduct(String name, BigDecimal price) {
        super(name, price);
    }

    @Override
    public void setWarrantyMonths(int months) {
        throw new UnsupportedOperationException("gift card has no warranty");
    }
}
