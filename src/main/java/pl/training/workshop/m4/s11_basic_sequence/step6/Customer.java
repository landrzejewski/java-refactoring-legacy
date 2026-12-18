package pl.training.workshop.m4.s11_basic_sequence.step6;

/** Krok 6: licznik zamówień prywatny, zwiększa go tylko {@code registerOrder} (4.7). */
class Customer {
    private final String id;
    private final String email;
    private int orders;

    Customer(String id, String email) {
        this.id = id;
        this.email = email;
    }

    String id() {
        return id;
    }

    String email() {
        return email;
    }

    int orders() {
        return orders;
    }

    boolean isFirstOrder() {
        return orders == 0;
    }

    void registerOrder() {
        orders++;
    }
}
