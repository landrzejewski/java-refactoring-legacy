package pl.training.exercises.m4.ex04_inventory_names;

import org.junit.jupiter.api.DisplayName;

import pl.training.exercises.m4.ex04_inventory_names.start.PickingModule;
import pl.training.exercises.m4.ex04_inventory_names.start.WhInvSvc;

@DisplayName("m4/ex04 start")
final class StartTest extends InventoryContractTest {
    @Override
    protected InventoryApi newInventory() {
        return new WhInvSvc();
    }

    @Override
    protected Picking newPicking(InventoryApi inventory) {
        return new PickingModule((WhInvSvc) inventory);
    }
}
