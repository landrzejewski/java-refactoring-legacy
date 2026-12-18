package pl.training.workshop.m5.s09_sealed.start;

/** Opis metody płatności na potwierdzeniu zamówienia. Sygnatura {@code label(PaymentMethod)} - nie zmieniaj. */
public class PaymentLabel {
    public String label(PaymentMethod method) {
        if (method instanceof Card card) {
            String number = card.getNumber();
            return "Karta **** " + number.substring(number.length() - 4);
        } else if (method instanceof Transfer transfer) {
            return "Przelew z rachunku " + transfer.getIban();
        } else if (method instanceof Blik blik) {
            return "BLIK, telefon " + blik.getPhone();
        }
        throw new IllegalArgumentException("unsupported payment method: " + method.getClass().getSimpleName());
    }
}
