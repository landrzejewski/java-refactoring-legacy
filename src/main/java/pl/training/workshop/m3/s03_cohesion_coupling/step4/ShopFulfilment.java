package pl.training.workshop.m3.s03_cohesion_coupling.step4;

import pl.training.workshop.m3.s03_cohesion_coupling.Fulfilment;
import pl.training.workshop.m3.s03_cohesion_coupling.Order;

/** Punkt wejścia sceny: składa magazyny i trzy kanały sprzedaży. */
public final class ShopFulfilment implements Fulfilment {
    private final Inventory inventory = new Inventory();
    private final WarehouseSelector selector = new WarehouseSelector(inventory);
    private final OnlineCheckout online = new OnlineCheckout(inventory, selector);
    private final PhoneOrderDesk phone = new PhoneOrderDesk(inventory, selector);
    private final MarketplaceImport marketplace = new MarketplaceImport(inventory, selector);

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopFulfilment() {
    }

    @Override
    public void stock(String warehouse, String region, String sku, int quantity) {
        inventory.warehouse(warehouse, region).register(sku, quantity);
    }

    @Override
    public String placeOnline(Order order) {
        return online.place(order);
    }

    @Override
    public String placeByPhone(Order order) {
        return phone.place(order);
    }

    @Override
    public String importMarketplace(Order order) {
        return marketplace.importOrder(order);
    }

    @Override
    public int available(String warehouse, String sku) {
        return inventory.warehouse(warehouse).item(sku).getAvailable();
    }
}
