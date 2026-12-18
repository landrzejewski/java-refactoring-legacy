package pl.training.workshop.m5.s09_sealed.step4;

/**
 * Krok 4: usunięta gałąź {@code default}. Przy zamkniętej hierarchii była martwa dla obecnych podtypów, ale
 * wyłączała kontrolę kompletności: nowa metoda płatności dostałaby po cichu 5 dni zamiast błędu kompilacji.
 * Sygnatura {@code days(PaymentMethod)} - nie zmieniaj.
 */
public class SettlementSchedule {
    public int days(PaymentMethod method) {
        return switch (method) {
            case Card card -> 2;
            case Transfer transfer -> 1;
            case Blik blik -> 0;
        };
    }
}
