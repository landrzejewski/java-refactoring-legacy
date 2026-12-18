package pl.training.workshop.m4.s05_move.step2;

/** Klient sklepu z aktualną umową płatności. */
public class Customer {
    private final String id;
    private final String email;
    private PaymentAgreement agreement;

    public Customer(String id, String email, PaymentAgreement agreement) {
        this.id = id;
        this.email = email;
        this.agreement = agreement;
    }

    public String id() {
        return id;
    }

    public String email() {
        return email;
    }

    public PaymentAgreement agreement() {
        return agreement;
    }

    public void changeAgreement(PaymentAgreement agreement) {
        this.agreement = agreement;
    }
}
