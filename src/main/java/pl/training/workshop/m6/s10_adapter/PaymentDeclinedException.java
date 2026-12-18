package pl.training.workshop.m6.s10_adapter;

/** Odmowa obciążenia w SDK PayApi. */
public class PaymentDeclinedException extends RuntimeException {
    private final String reasonCode;

    public PaymentDeclinedException(String reasonCode) {
        super("payment declined: " + reasonCode);
        this.reasonCode = reasonCode;
    }

    public String reasonCode() {
        return reasonCode;
    }
}
