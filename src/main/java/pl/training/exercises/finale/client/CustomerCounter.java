package pl.training.exercises.finale.client;

import java.time.LocalDate;
import java.util.Map;

import pl.training.exercises.finale.domain.RentalOperations;

public final class CustomerCounter {
    private final RentalOperations operations;

    public CustomerCounter(RentalOperations operations) {
        this.operations = operations;
    }

    public String rent(Map<String, String> request) {
        return operations.rent(request);
    }

    public String giveBack(String rentalId, String returned) {
        return operations.giveBack(rentalId, LocalDate.parse(returned));
    }
}
