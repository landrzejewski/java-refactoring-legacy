package pl.training.workshop.exercise.m3.domain;

/** Sprzęt oddany do serwisu. */
public class RepairPool extends EquipmentPool {
    public RepairPool(String equipment, int total) {
        super(equipment, total);
    }

    @Override
    public void reserve() {
        throw new UnsupportedOperationException("sprzet w serwisie");
    }

    @Override
    public void giveBack() {
        throw new UnsupportedOperationException("sprzet w serwisie");
    }
}
