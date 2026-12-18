package pl.training.workshop.m4.s11_basic_sequence.step5;

/** Krok 5: klient odpowiada na pytanie „czy to pierwsze zamówienie”, bo ma licznik zamówień. */
class Customer {
    final String id;
    final String email;
    int orders;

    Customer(String id, String email) {
        this.id = id;
        this.email = email;
    }

    boolean isFirstOrder() {
        return orders == 0;
    }
}
