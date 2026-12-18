package pl.training.workshop.m5.s05_extract_interface.step3;

import java.math.BigDecimal;

import pl.training.workshop.m5.s05_extract_interface.VatRate;

/** Opłata za dostawę doliczana do faktury. Zawsze ze stawką podstawową VAT. */
public class DeliveryCharge implements Billable {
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

    @Override
    public String name() {
        return "Dostawa: " + carrier;
    }

    @Override
    public BigDecimal netAmount() {
        return net;
    }

    @Override
    public VatRate vatRate() {
        return VatRate.STANDARD;
    }
}
