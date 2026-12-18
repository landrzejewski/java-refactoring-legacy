package pl.training.workshop.m5.s09_sealed.step4;

/** Krok 3: wyczerpujący {@code switch} bez {@code default} - kompilator pilnuje kompletności. */
public class PaymentLabel {
    public String label(PaymentMethod method) {
        return switch (method) {
            case Card card -> "Karta **** " + card.number().substring(card.number().length() - 4);
            case Transfer transfer -> "Przelew z rachunku " + transfer.iban();
            case Blik blik -> "BLIK, telefon " + blik.phone();
        };
    }
}
