package pl.training.workshop.m3.s02c_lsp;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02c start")
final class StartTest extends CreditsContractTest {
    @Override
    protected Wallet wallet() {
        return new pl.training.workshop.m3.s02c_lsp.start.CustomerCredits();
    }

    @Override
    protected List<SpendableView> spendableSubtypes(BigDecimal initialBalance) {
        return pl.training.workshop.m3.s02c_lsp.start.CreditTypes.spendableSubtypes(initialBalance);
    }

    @Override
    protected Set<String> knownViolations() {
        return Set.of("LockedBonusCredit");
    }
}
