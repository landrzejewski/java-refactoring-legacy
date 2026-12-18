package pl.training.exercises.m4.ex02_parcel_cost;

/** Adres doręczenia. Miejscowości oddalone kurier obsługuje z dopłatą. Kontrakt - nie zmieniaj. */
public record DeliveryAddress(String city, boolean remote) {
    public boolean isRemote() {
        return remote;
    }
}
