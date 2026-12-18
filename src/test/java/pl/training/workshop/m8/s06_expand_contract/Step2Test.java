package pl.training.workshop.m8.s06_expand_contract;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s06 step2")
final class Step2Test extends ExpandContractContractTest {
    @Override
    protected Customers customers(CustomerTable table, FeatureFlags flags) {
        return pl.training.workshop.m8.s06_expand_contract.step2.CustomerModule.create(table, flags);
    }

    @Override
    protected boolean usesRolloutPolicy() {
        return true;
    }

    @Override
    protected boolean writesNewColumns() {
        return true;
    }

    @Override
    protected Optional<Backfill> backfill(CustomerTable table) {
        return Optional.empty();
    }
}
