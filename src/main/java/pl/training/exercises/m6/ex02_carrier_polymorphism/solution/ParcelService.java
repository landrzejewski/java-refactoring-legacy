package pl.training.exercises.m6.ex02_carrier_polymorphism.solution;

/** Kontrola paczek przed nadaniem. */
public class ParcelService {
    public int maxParcelWeight(Carrier carrier) {
        return carrier.maxParcelWeight();
    }
}
