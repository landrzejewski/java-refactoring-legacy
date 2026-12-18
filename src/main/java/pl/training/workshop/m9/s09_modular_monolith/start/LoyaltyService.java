package pl.training.workshop.m9.s09_modular_monolith.start;

/**
 * Program lojalnościowy. Publiczna klasa, z której korzystają też klienci spoza sklepu (np. aplikacja
 * infolinii pyta o saldo przez {@link #points(String)}).
 *
 * <p>Punkty trzyma w kolumnie tabeli klientów, a dane zamówienia czyta wprost z tabeli zamówień.
 * W importach nie widać żadnej zależności od zamówień - jest w bazie (slajd 9: „Postacie sprzężenia”).
 */
public class LoyaltyService {

    /** Nalicza punkty za opłacone zamówienie: 1 pkt za każde pełne 10 zł, stały klient (10+ zamówień) podwójnie. */
    public int awardPoints(String orderId) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);
        int points = pointsFor(c, (double) o[4]);
        c[6] = (int) c[6] + points;
        return points;
    }

    /** Odbiera punkty za zwrot - według tej samej reguły, saldo nie spada poniżej zera. */
    public int revokePoints(String orderId, double refund) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);
        int points = pointsFor(c, refund);
        c[6] = Math.max(0, (int) c[6] - points);
        return points;
    }

    public int points(String customerId) {
        return (int) LegacyDb.CUSTOMERS.get(customerId)[6];
    }

    private int pointsFor(Object[] customer, double amount) {
        int points = (int) (amount / 10);
        if ((int) customer[5] >= 10) {
            points = points * 2;
        }
        return points;
    }
}
