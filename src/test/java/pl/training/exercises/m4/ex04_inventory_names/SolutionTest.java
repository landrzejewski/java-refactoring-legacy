package pl.training.exercises.m4.ex04_inventory_names;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.exercises.m4.ex04_inventory_names.solution.PickingModule;
import pl.training.exercises.m4.ex04_inventory_names.solution.WhInvSvc;

@DisplayName("m4/ex04 solution")
final class SolutionTest extends InventoryContractTest {
    @Override
    protected InventoryApi newInventory() {
        return new WhInvSvc();
    }

    @Override
    protected Picking newPicking(InventoryApi inventory) {
        return new PickingModule((WhInvSvc) inventory);
    }

    @Test
    @DisplayName("okres przejściowy: isAvailable działa, chk jest @Deprecated")
    void publicRenameUsesTransitionPeriod() throws NoSuchMethodException {
        WhInvSvc inventory = new WhInvSvc();
        inventory.receive("KAWA-1KG", 1);
        assertTrue(inventory.isAvailable("KAWA-1KG", 1));
        assertTrue(WhInvSvc.class.getMethod("chk", String.class, int.class).isAnnotationPresent(Deprecated.class));
    }
}
