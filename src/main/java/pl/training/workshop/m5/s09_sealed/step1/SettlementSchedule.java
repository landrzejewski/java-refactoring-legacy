package pl.training.workshop.m5.s09_sealed.step1;

/**
 * Po ilu dniach roboczych operator przekazuje pieniądze sklepowi. Nowszy kod: {@code switch} po typach (Java 21),
 * ale z gałęzią {@code default}, która po cichu obsłuży każdą nową metodę płatności „ostrożnym” terminem.
 * Sygnatura {@code days(PaymentMethod)} - nie zmieniaj.
 */
public class SettlementSchedule {
    public int days(PaymentMethod method) {
        return switch (method) {
            case Card card -> 2;
            case Transfer transfer -> 1;
            case Blik blik -> 0;
            default -> 5;
        };
    }
}
