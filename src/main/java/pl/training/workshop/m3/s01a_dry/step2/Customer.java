package pl.training.workshop.m3.s01a_dry.step2;

/** Klient. {@code isRegular()} to próg reguły stałego klienta zapisany po raz drugi, w innej postaci. */
record Customer(String name, int ordersCount) {

    boolean isRegular() {
        return ordersCount > 9;
    }
}
