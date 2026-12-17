package pl.training.exercises.m9.ex03_billing_events.solution.billing;

final class Invoice {

    private final String id;
    private final String email;
    private final int amount;
    private boolean paid;

    Invoice(String id, String email, int amount) {
        this.id = id;
        this.email = email;
        this.amount = amount;
    }

    InvoicePaid pay() {
        paid = true;
        return new InvoicePaid(id, email, amount);
    }

    boolean isPaid() {
        return paid;
    }

    String status() {
        return paid ? "OPLACONA" : "WYSTAWIONA";
    }

    String id() {
        return id;
    }

    int amount() {
        return amount;
    }
}
