package pl.training.workshop.m5.s09_sealed.step1;

/** Opis metody płatności na potwierdzeniu zamówienia. Sygnatura {@code label(PaymentMethod)} - nie zmieniaj. */
public class PaymentLabel {
    public String label(PaymentMethod method) {
        if (method instanceof Card card) {
            String number = card.number();
            return "Karta **** " + number.substring(number.length() - 4);
        } else if (method instanceof Transfer transfer) {
            return "Przelew z rachunku " + transfer.iban();
        } else if (method instanceof Blik blik) {
            return "BLIK, telefon " + blik.phone();
        }
        throw new IllegalArgumentException("unsupported payment method: " + method.getClass().getSimpleName());
    }
}
