package pl.training.workshop.m5.s02_push_down.step3;

import java.math.BigDecimal;

import pl.training.workshop.m5.s02_push_down.WarrantyInfo;

/** Elektronika. Krok 2: tylko ona ma gwarancję - pole i metody przeniesione w dół z {@code Product}. */
public class Electronics extends Product implements WarrantyInfo {
    private int warrantyMonths;

    public Electronics(String name, BigDecimal price) {
        super(name, price);
    }

    public void setWarrantyMonths(int months) {
        this.warrantyMonths = months;
    }

    @Override
    public int warrantyMonths() {
        return warrantyMonths;
    }
}
