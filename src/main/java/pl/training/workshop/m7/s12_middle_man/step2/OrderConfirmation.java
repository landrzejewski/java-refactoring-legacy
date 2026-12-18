package pl.training.workshop.m7.s12_middle_man.step2;

/** Potwierdzenie zamówienia: adres e-mail odbiorcy. */
public class OrderConfirmation {
    private final CustomerDirectory directory;

    public OrderConfirmation(CustomerDirectory directory) {
        this.directory = directory;
    }

    public String recipient(long customerId) {
        return directory.email(customerId);
    }
}
