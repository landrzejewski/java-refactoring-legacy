package pl.training.exercises.m4.ex04_inventory_names.solution;

import pl.training.exercises.m4.ex04_inventory_names.Picking;

/** Kompletacja: przełączona na nowe nazwy {@code isAvailable} i {@code release}. */
public class PickingModule implements Picking {
    private final WhInvSvc inventory;

    public PickingModule(WhInvSvc inventory) {
        this.inventory = inventory;
    }

    @Override
    public String pick(String orderId, String sku, int quantity) {
        if (!inventory.isAvailable(sku, quantity)) {
            return orderId + ": brak " + sku;
        }
        return orderId + ": wydano " + quantity + " x " + sku + ", zostało " + inventory.release(sku, quantity);
    }
}
