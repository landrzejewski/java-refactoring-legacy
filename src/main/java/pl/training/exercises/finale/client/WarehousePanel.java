package pl.training.exercises.finale.client;

import pl.training.exercises.finale.domain.RentalOperations;

public final class WarehousePanel {
    private final RentalOperations operations;

    public WarehousePanel(RentalOperations operations) {
        this.operations = operations;
    }

    public String deliver(String equipment, int count) {
        operations.addEquipment(equipment, count);
        return operations.availability();
    }

    public String availability() {
        return operations.availability();
    }
}
