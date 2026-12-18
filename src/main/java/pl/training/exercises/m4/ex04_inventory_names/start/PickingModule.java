package pl.training.exercises.m4.ex04_inventory_names.start;

import pl.training.exercises.m4.ex04_inventory_names.Picking;

/** Kompletacja: nasz klient metody {@code chk}. Nie zmieniaj konstruktora - używają go testy. */
public class PickingModule implements Picking {
    private final WhInvSvc inventory;

    public PickingModule(WhInvSvc inventory) {
        this.inventory = inventory;
    }

    @Override
    public String pick(String orderId, String sku, int quantity) {
        if (!inventory.chk(sku, quantity)) {
            return orderId + ": brak " + sku;
        }
        return orderId + ": wydano " + quantity + " x " + sku + ", zostało " + inventory.take(sku, quantity);
    }
}
