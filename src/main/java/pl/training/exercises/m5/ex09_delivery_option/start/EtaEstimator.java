package pl.training.exercises.m5.ex09_delivery_option.start;

/** Szacowany czas dostawy w dniach roboczych. Sygnatura {@code days(DeliveryOption)} - nie zmieniaj. */
public class EtaEstimator {
    public int days(DeliveryOption option) {
        if (option instanceof Courier) {
            return 1;
        } else if (option instanceof Locker) {
            return 2;
        } else if (option instanceof Pickup pickup) {
            // sklepy warszawskie mają towar na miejscu, pozostałe czekają na dostawę z magazynu
            return pickup.getStoreId().startsWith("WAW") ? 0 : 3;
        }
        throw new IllegalArgumentException("unknown delivery option: " + option.getClass().getSimpleName());
    }
}
