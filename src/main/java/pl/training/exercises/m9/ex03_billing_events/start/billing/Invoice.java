package pl.training.exercises.m9.ex03_billing_events.start.billing;

class Invoice {

    final String id;
    final String email;
    final int amount;
    String status = "WYSTAWIONA";

    Invoice(String id, String email, int amount) {
        this.id = id;
        this.email = email;
        this.amount = amount;
    }
}
