package pl.training.workshop.exercise.m3.client;

import pl.training.workshop.exercise.m3.domain.RentalOperations;

public final class ManagerPanel {
    private final RentalOperations operations;

    public ManagerPanel(RentalOperations operations) {
        this.operations = operations;
    }

    public String importFromPartner(String line) {
        return operations.importFromPartner(line);
    }

    public String report() {
        return operations.dailyReport();
    }
}
