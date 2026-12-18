package pl.training.exercises.m3.ex00_delivery_zones.start;

import java.math.BigDecimal;

import pl.training.exercises.m3.ex00_delivery_zones.DeliveryDocuments;
import pl.training.exercises.m3.ex00_delivery_zones.Parcel;

/** Start: cennik dostawy zapisany trzy razy, w trzech różnych postaciach. */
public final class Delivery implements DeliveryDocuments {
    private final CheckoutSummary checkout = new CheckoutSummary();
    private final ShippingLabel labels = new ShippingLabel();
    private final CourierInvoiceCheck courier = new CourierInvoiceCheck();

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
