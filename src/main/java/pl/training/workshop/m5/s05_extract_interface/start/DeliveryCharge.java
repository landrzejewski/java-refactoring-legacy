package pl.training.workshop.m5.s05_extract_interface.start;

import java.math.BigDecimal;

/** Opłata za dostawę doliczana do faktury. Zawsze ze stawką podstawową VAT. */
public class DeliveryCharge {
    private final String carrier;
    private final BigDecimal net;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public DeliveryCharge(String carrier, BigDecimal net) {
        this.carrier = carrier;
        this.net = net;
    }

    public String carrier() {
        return carrier;
    }

    public BigDecimal net() {
        return net;
    }
}
