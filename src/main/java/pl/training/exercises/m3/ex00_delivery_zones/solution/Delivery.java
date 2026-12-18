package pl.training.exercises.m3.ex00_delivery_zones.solution;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.DeliveryDocuments;
import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/** Rozwiązanie: cennik ma jednego właściciela, {@link DeliveryTariff}. */
public final class Delivery implements DeliveryDocuments {
    private final DeliveryTariff tariff = new DeliveryTariff();
    private final CheckoutSummary checkout = new CheckoutSummary(tariff);
    private final ShippingLabel labels = new ShippingLabel(tariff);
    private final CourierInvoiceCheck courier = new CourierInvoiceCheck(tariff);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Delivery() {
    }

    @Override
    public BigDecimal checkoutShipping(Parcel parcel) {
        return checkout.shipping(parcel);
    }

    @Override
    public String label(String orderId, Parcel parcel) {
        return labels.print(orderId, parcel);
    }

    @Override
    public boolean courierInvoiceMatches(Parcel parcel, BigDecimal charged) {
        return courier.matches(parcel, charged);
    }
}
