package pl.training.workshop.m4.s11_basic_sequence.step3;

/** Klient z publicznym licznikiem zamówień. */
class Customer {
    final String id;
    final String email;
    int orders;

    Customer(String id, String email) {
        this.id = id;
        this.email = email;
    }
}
