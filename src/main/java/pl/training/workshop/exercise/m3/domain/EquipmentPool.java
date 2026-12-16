package pl.training.workshop.exercise.m3.domain;

/** Pula sprzętu jednego rodzaju. {@link #reserve} przy dostępnych sztukach zmniejsza ich liczbę o 1. */
public class EquipmentPool {
    private final String equipment;
    private int total;
    private int available;

    public EquipmentPool(String equipment, int total) {
        this.equipment = equipment;
        this.total = total;
        this.available = total;
    }

    public void reserve() {
        if (available == 0) {
            throw new IllegalStateException("brak sztuk: " + equipment);
        }
        available--;
    }

    public void giveBack() {
        available++;
    }

    public void add(int count) {
        total += count;
        available += count;
    }

    public String equipment() {
        return equipment;
    }

    public int total() {
        return total;
    }

    public int available() {
        return available;
    }
}
