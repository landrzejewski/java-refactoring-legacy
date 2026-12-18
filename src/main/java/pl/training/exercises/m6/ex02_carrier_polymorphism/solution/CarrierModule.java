package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

import java.time.LocalTime;
import java.util.Map;

import pl.training.exercises.m6.ex02_carrier_polymorphism.CarrierCatalog;

/** Punkt wejścia testów: składa mapper i trzy serwisy. Nie zmieniaj sygnatury konstruktora. */
public class CarrierModule implements CarrierCatalog {
    private final CarrierMapper mapper = new CarrierMapper();
    private final ParcelService parcels = new ParcelService();
    private final TrackingService tracking = new TrackingService();
    private final DispatchService dispatch = new DispatchService();

    public CarrierModule() {
    }

    @Override
    public int maxParcelWeight(Map<String, Object> row) {
        return parcels.maxParcelWeight(mapper.fromRow(row));
    }

    @Override
    public String trackingUrl(Map<String, Object> row, String parcelNumber) {
        return tracking.trackingUrl(mapper.fromRow(row), parcelNumber);
    }

    @Override
    public LocalTime pickupCutoff(Map<String, Object> row) {
        return dispatch.pickupCutoff(mapper.fromRow(row));
    }
}
