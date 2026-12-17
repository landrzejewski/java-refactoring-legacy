package pl.training.exercises.m5.ex02_fleet.solution;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import pl.training.exercises.m5.ex02_fleet.FleetService;

public class FleetOffice implements FleetService {

    private final Map<String, Vehicle> vehicles = new HashMap<>();

    @Override
    public void registerCar(String plate, String model) {
        register(Vehicle.car(plate, model));
    }

    @Override
    public void registerElectricCar(String plate, String model, int rangeKm) {
        if (rangeKm <= 0) {
            throw new IllegalArgumentException("Zasieg musi byc dodatni: " + rangeKm);
        }
        register(Vehicle.electricCar(plate, model, rangeKm));
    }

    @Override
    public void registerVan(String plate, String model) {
        register(Vehicle.van(plate, model));
    }

    @Override
    public void registerTruck(String plate, String model, int payloadKg) {
        if (payloadKg <= 0) {
            throw new IllegalArgumentException("Ladownosc musi byc dodatnia: " + payloadKg);
        }
        register(Vehicle.truck(plate, model, payloadKg));
    }

    @Override
    public void attachTrailer(String plate) {
        findTruck(plate).attachTrailer();
    }

    @Override
    public int loadCapacityKg(String plate) {
        return findTruck(plate).maxLoadKg();
    }

    @Override
    public BigDecimal tripCost(String plate, int distanceKm) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Dystans musi byc dodatni: " + distanceKm);
        }
        return find(plate).tripCost(distanceKm);
    }

    @Override
    public String describe(String plate) {
        return find(plate).describe();
    }

    private void register(Vehicle vehicle) {
        if (vehicles.containsKey(vehicle.getPlate())) {
            throw new IllegalArgumentException("Pojazd juz zarejestrowany: " + vehicle.getPlate());
        }
        vehicles.put(vehicle.getPlate(), vehicle);
    }

    private Vehicle find(String plate) {
        Vehicle vehicle = vehicles.get(plate);
        if (vehicle == null) {
            throw new IllegalArgumentException("Nieznany pojazd: " + plate);
        }
        return vehicle;
    }

    private Truck findTruck(String plate) {
        if (find(plate) instanceof Truck truck) {
            return truck;
        }
        throw new IllegalArgumentException("Pojazd nie jest ciezarowka: " + plate);
    }
}
