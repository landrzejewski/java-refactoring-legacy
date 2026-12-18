package pl.training.exercises.m3.ex03_loyalty_account.solution;

/** Infolinia: zleca wymianę kontu. */
class HotlineVoucher {

    void issue(LoyaltyAccount account, int points) {
        account.redeem(points);
    }
}
