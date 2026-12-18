package pl.training.exercises.m5.ex09_delivery_option.solution;

/** Szacowany czas dostawy: wyczerpujący {@code switch} bez {@code default}. */
public class EtaEstimator {
    public int days(DeliveryOption option) {
        return switch (option) {
            case Courier courier -> 1;
            case Locker locker -> 2;
            // sklepy warszawskie mają towar na miejscu, pozostałe czekają na dostawę z magazynu
            case Pickup pickup -> pickup.storeId().startsWith("WAW") ? 0 : 3;
        };
    }
}
