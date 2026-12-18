package pl.training.workshop.m8.s07_adr.step1.pricing;

/**
 * Krok 1: spełnienie R1 - cennik nie zna powiadomień (Change Signature, wynik zamiast efektu ubocznego).
 * <p>
 * Co się zmieniło: zniknęły pole mailera, konstruktor, parametr {@code organizer} i import
 * pakietu {@code notification}; metoda zwraca {@link Quote} z flagą rabatu. Co bez zmian:
 * kwota i zaokrąglenie. R2 jest nadal naruszona - to osobny krok z osobnym dowodem.
 */
public final class TicketPricing {
    public Quote total(int tickets, double unitPrice) {
        double sum = unitPrice * tickets;
        boolean groupDiscount = tickets >= 10;
        if (groupDiscount) {
            sum = sum - sum * 0.10;
        }
        return new Quote(Math.round(sum * 100) / 100.0, groupDiscount);
    }
}
