package pl.training.exercises.finale.client;

import pl.training.exercises.finale.domain.RentalOperations;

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
