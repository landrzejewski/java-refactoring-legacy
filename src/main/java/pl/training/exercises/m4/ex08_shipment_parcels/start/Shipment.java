package pl.training.exercises.m4.ex08_shipment_parcels.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m4.ex08_shipment_parcels.Parcel;
import pl.training.exercises.m4.ex08_shipment_parcels.ShipmentView;

/** Przesyłka. Tu pracujesz. Nie zmieniaj konstruktora - używają go testy. */
public class Shipment implements ShipmentView {
    private final String id;
    private final List<Parcel> parcels = new ArrayList<>();
    private BigDecimal totalWeight = BigDecimal.ZERO;

    public Shipment(String id) {
        this.id = id;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public List<Parcel> parcels() {
        return parcels;
    }

    @Override
    public BigDecimal totalWeight() {
        return totalWeight;
    }

    public void recalculateWeight() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Parcel parcel : parcels) {
            sum = sum.add(parcel.weightKg());
        }
        totalWeight = sum;
    }
}
