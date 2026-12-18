package pl.training.exercises.m6.ex02_carrier_polymorphism.start;

/** Kontrola paczek przed nadaniem. */
public class ParcelService {
    public int maxParcelWeight(Carrier carrier) {
        return switch (carrier.getType()) {
            case DPD -> 31;
            case INPOST -> 25;
            case POCZTA -> 20;
        };
    }
}
