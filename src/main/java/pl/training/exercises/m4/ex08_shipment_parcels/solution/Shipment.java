package pl.training.exercises.m4.ex08_shipment_parcels.solution;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m4.ex08_shipment_parcels.Parcel;
import pl.training.exercises.m4.ex08_shipment_parcels.ShipmentView;

/**
 * Rozwiązanie: przesyłka sama pilnuje limitu wagi i sumy. Getter zwraca niezmienną kopię - zmiana zrobiona
 * dopiero po przełączeniu obu klientów na {@code addParcel}/{@code removeParcel}.
 */
public class Shipment implements ShipmentView {
    private static final BigDecimal MAX_SHIPMENT_WEIGHT_KG = new BigDecimal("31.5");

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
        return List.copyOf(parcels);
    }

    @Override
    public BigDecimal totalWeight() {
        return totalWeight;
    }

    public void addParcel(Parcel parcel) {
        if (totalWeight.add(parcel.weightKg()).compareTo(MAX_SHIPMENT_WEIGHT_KG) > 0) {
            throw new IllegalStateException("przesyłka " + id + " przekroczy 31.5 kg");
        }
        parcels.add(parcel);
        recalculateWeight();
    }

    public void removeParcel(String parcelId) {
        parcels.removeIf(parcel -> parcel.id().equals(parcelId));
        recalculateWeight();
    }

    private void recalculateWeight() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Parcel parcel : parcels) {
            sum = sum.add(parcel.weightKg());
        }
        totalWeight = sum;
    }
}
