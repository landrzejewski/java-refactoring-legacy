package pl.training.workshop.exercise.m3.client;

import pl.training.workshop.exercise.m3.domain.RentalOperations;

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
