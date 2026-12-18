package pl.training.workshop.m9.s05_bounded_context.step5.accounting;

import java.util.HashMap;
import java.util.Map;

/** Dane należące do księgowości: konto przychodu dla SKU. Wcześniej było polem wspólnego {@code Product}. */
public class RevenueAccounts {
    private final Map<String, String> accounts = new HashMap<>();

    public void register(String sku, String revenueAccount) {
        accounts.put(sku, revenueAccount);
    }

    String accountFor(String sku) {
        return accounts.get(sku);
    }
}
