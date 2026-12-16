package pl.training.workshop.exercise.m3.domain;

import java.time.LocalDate;
import java.util.Map;

public interface RentalOperations {
    String rent(Map<String, String> request);

    String giveBack(String rentalId, LocalDate returned);

    String importFromPartner(String line);

    void addEquipment(String equipment, int count);

    String availability();

    String dailyReport();
}
