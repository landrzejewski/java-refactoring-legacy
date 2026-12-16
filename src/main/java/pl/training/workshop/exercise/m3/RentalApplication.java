package pl.training.workshop.exercise.m3;

import java.util.List;
import java.util.Map;

import pl.training.workshop.exercise.m3.client.CustomerCounter;
import pl.training.workshop.exercise.m3.client.ManagerPanel;
import pl.training.workshop.exercise.m3.client.WarehousePanel;
import pl.training.workshop.exercise.m3.domain.EquipmentPool;
import pl.training.workshop.exercise.m3.domain.RentalOperations;
import pl.training.workshop.exercise.m3.domain.RentalService;
import pl.training.workshop.exercise.m3.domain.RepairPool;

public final class RentalApplication {
    public record Panels(CustomerCounter counter, WarehousePanel warehouse, ManagerPanel manager) {
    }

    private RentalApplication() {
    }

    public static void main(String[] args) {
        System.out.print(run());
    }

    /** Składa nową, niezależną wypożyczalnię. Testy korzystają tylko z tej metody. */
    public static Panels create() {
        RentalOperations operations = new RentalService(List.of(
                new EquipmentPool("BIKE", 3),
                new EquipmentPool("EBIKE", 1),
                new EquipmentPool("KAYAK", 2),
                new RepairPool("BIKE", 2)));
        return new Panels(new CustomerCounter(operations), new WarehousePanel(operations),
                new ManagerPanel(operations));
    }

    public static String run() {
        Panels panels = create();
        CustomerCounter counter = panels.counter();
        WarehousePanel warehouse = panels.warehouse();
        ManagerPanel manager = panels.manager();

        return String.join("\n",
                counter.rent(Map.of("phone", "600100200", "equipment", "BIKE", "days", "3",
                        "start", "2026-07-01")),
                counter.rent(Map.of("phone", "600100201", "equipment", "EBIKE", "days", "10",
                        "start", "2026-07-01", "insurance", "tak")),
                counter.rent(Map.of("phone", "000100202", "equipment", "KAYAK", "days", "2",
                        "start", "2026-07-02")),
                counter.rent(Map.of("phone", "600100203", "equipment", "EBIKE", "start", "2026-07-02")),
                counter.rent(Map.of("phone", "123", "start", "2026-07-02")),
                counter.rent(Map.of("phone", "600100204", "days", "0", "start", "2026-07-02")),
                counter.rent(Map.of("phone", "600100205", "equipment", "SUP", "start", "2026-07-02")),
                warehouse.availability(),
                counter.giveBack("W-0001", "2026-07-04"),
                counter.giveBack("W-0002", "2026-07-08"),
                counter.giveBack("W-0003", "2026-07-07"),
                counter.giveBack("W-0003", "2026-07-07"),
                counter.giveBack("W-0099", "2026-07-07"),
                manager.importFromPartner("600100206;BIKE;8;2026-07-01;432.00"),
                warehouse.deliver("EBIKE", 2),
                manager.report());
    }
}
