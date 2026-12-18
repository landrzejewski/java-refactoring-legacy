package pl.training.exercises.m9.ex07_loyalty_account.solution;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m9.ex07_loyalty_account.BeforeSave;
import pl.training.exercises.m9.ex07_loyalty_account.ConcurrentModification;

/** Repozytorium z blokadą optymistyczną: {@code UPDATE ... WHERE id = ? AND version = ?}. */
class AccountRepository {
    private final Map<String, LoyaltyAccount> rows = new HashMap<>();
    private final BeforeSave beforeSave;

    AccountRepository(BeforeSave beforeSave) {
        this.beforeSave = beforeSave;
    }

    LoyaltyAccount load(String customerId) {
        LoyaltyAccount row = rows.get(customerId);
        return row == null ? new LoyaltyAccount(customerId) : row.copy();
    }

    void save(LoyaltyAccount account) {
        beforeSave.beforeSave(account.customerId());
        LoyaltyAccount stored = rows.get(account.customerId());
        int storedVersion = stored == null ? 0 : stored.version();
        if (storedVersion != account.version()) {
            throw new ConcurrentModification(account.customerId());
        }
        rows.put(account.customerId(), account.nextVersion());
    }
}
