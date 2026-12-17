package pl.training.exercises.m5.ex02_fleet;

import java.math.BigDecimal;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Nieznana albo powtórzona rejestracja, niedodatnie liczby oraz operacja ciężarówki wywołana dla innego pojazdu
 * kończą się {@link IllegalArgumentException}. Druga naczepa kończy się {@link IllegalStateException}.
 */
public interface FleetService {

    void registerCar(String plate, String model);

    void registerElectricCar(String plate, String model, int rangeKm);

    void registerVan(String plate, String model);

    void registerTruck(String plate, String model, int payloadKg);

    void attachTrailer(String plate);

    int loadCapacityKg(String plate);

    BigDecimal tripCost(String plate, int distanceKm);

    String describe(String plate);
}
