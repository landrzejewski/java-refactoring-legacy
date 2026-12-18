package pl.training.workshop.m8.s06_expand_contract;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;

@DisplayName("m8/s06 start")
final class StartTest extends ExpandContractContractTest {
    @Override
    protected Customers customers(CustomerTable table, FeatureFlags flags) {
        return pl.training.workshop.m8.s06_expand_contract.start.CustomerModule.create(table, flags);
    }

    @Override
    protected boolean usesRolloutPolicy() {
        return false;
    }

    @Override
    protected boolean writesNewColumns() {
        return false;
    }

    @Override
    protected Optional<Backfill> backfill(CustomerTable table) {
        return Optional.empty();
    }
}
