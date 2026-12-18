package pl.training.workshop.m8.s06_expand_contract;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("m8/s06 step4")
final class Step4Test extends ExpandContractContractTest {
    @Override
    protected Customers customers(CustomerTable table, FeatureFlags flags) {
        return pl.training.workshop.m8.s06_expand_contract.step4.CustomerModule.create(table, flags);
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
        return Optional.of(new pl.training.workshop.m8.s06_expand_contract.step4.NameBackfill(table));
    }

    @Test
    @DisplayName("read-split-name decyduje, z których kolumn czyta nowa wersja")
    void readSwitchSelectsColumns() {
        Customers customers = customers();
        table.insert("K9", Map.of("name", "X Y", "first_name", "Jan", "last_name", "Kowalski"));
        assertEquals("X Y", customers.displayName("K9"));
        flags.set(new RolloutPolicy(FeatureFlags.READ_SPLIT_NAME, 0, Set.of("K9"), false));
        assertEquals("Jan Kowalski", customers.displayName("K9"));
    }

    @Test
    @DisplayName("powitanie po imieniu z nową kolumną: imię dwuczłonowe w całości")
    void friendlyGreetingUsesFirstNameColumn() {
        flags.set(new RolloutPolicy(FeatureFlags.FRIENDLY_GREETING, 100, Set.of(), false))
                .set(new RolloutPolicy(FeatureFlags.READ_SPLIT_NAME, 100, Set.of(), false));
        Customers customers = customers();
        customers.register("K1", "Anna Maria", "Nowak");
        assertEquals("Cześć, Anna Maria!", customers.greeting("K1"));
    }
}
