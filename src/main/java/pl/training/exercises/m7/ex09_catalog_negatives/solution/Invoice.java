package pl.training.exercises.m7.ex09_catalog_negatives.solution;

/** Faktura. „Nieopłacona” to termin działu księgowości. */
class Invoice {
    private final String customerId;
    private final String number;
    private final boolean paid;

    Invoice(String customerId, String number, boolean paid) {
        this.customerId = customerId;
        this.number = number;
        this.paid = paid;
    }

    String customerId() {
        return customerId;
    }

    String number() {
        return number;
    }

    boolean isUnpaid() {
        return !paid;
    }
}
