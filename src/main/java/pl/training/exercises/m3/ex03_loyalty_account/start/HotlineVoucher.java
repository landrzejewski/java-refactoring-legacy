package pl.training.exercises.m3.ex03_loyalty_account.start;

import pl.training.exercises.m3.ex03_loyalty_account.NotEnoughPoints;

/** Infolinia: ta sama reguła salda, zapisana inaczej. */
class HotlineVoucher {

    void issue(LoyaltyAccount account, int points) {
        int left = account.getPoints() - points;
        if (left < 0) {
            throw new NotEnoughPoints(account.getPoints(), points);
        }
        account.setPoints(left);
    }
}
