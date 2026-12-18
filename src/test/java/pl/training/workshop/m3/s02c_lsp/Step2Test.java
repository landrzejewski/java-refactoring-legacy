package pl.training.workshop.m3.s02c_lsp;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m3/s02c step2")
final class Step2Test extends CreditsContractTest {
    @Override
    protected Wallet wallet() {
        return new pl.training.workshop.m3.s02c_lsp.step2.CustomerCredits();
    }

    @Override
    protected List<SpendableView> spendableSubtypes(BigDecimal initialBalance) {
        return pl.training.workshop.m3.s02c_lsp.step2.CreditTypes.spendableSubtypes(initialBalance);
    }

    @Override
    protected Set<String> knownViolations() {
        return Set.of();
    }
}
