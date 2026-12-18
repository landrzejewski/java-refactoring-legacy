package pl.training.exercises.m9.ex07_loyalty_account.start;

import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m9.ex07_loyalty_account.BeforeSave;

/** Repozytorium w pamięci zachowujące się jak baza. Zapis bez wersji: ostatni wygrywa. */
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
        beforeSave.beforeSave(account.getCustomerId());
        rows.put(account.getCustomerId(), account.copy());
    }
}
