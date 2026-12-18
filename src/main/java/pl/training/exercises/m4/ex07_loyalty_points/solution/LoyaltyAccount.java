package pl.training.exercises.m4.ex07_loyalty_points.solution;

/**
 * Rozwiązanie: pola prywatne, odczyt przez {@code getX()} (eksport działa jak Jackson), a zmiany przez trzy
 * operacje dziedziny. Każda zachowuje dokładnie regułę, która była u klienta:
 * {@code spend} sprawdza saldo jak dawny {@code RewardService}, {@code revoke} pozwala zejść poniżej zera
 * jak dawny {@code ReturnService}.
 */
public class LoyaltyAccount {
    private final String customerId;
    private int points;

    public LoyaltyAccount(String customerId, int points) {
        this.customerId = customerId;
        this.points = points;
    }

    public String getCustomerId() {
        return customerId;
    }

    public int getPoints() {
        return points;
    }

    /** Punkty za zakup. */
    public int earn(int earned) {
        points += earned;
        return points;
    }

    /** Wymiana na nagrodę: tylko gdy wystarczy punktów. */
    public int spend(int cost) {
        if (points < cost) {
            throw new IllegalStateException("za mało punktów na koncie " + customerId);
        }
        points -= cost;
        return points;
    }

    /** Korekta po zwrocie towaru: odbiera punkty, saldo może spaść poniżej zera. */
    public int revoke(int revoked) {
        points -= revoked;
        return points;
    }
}
