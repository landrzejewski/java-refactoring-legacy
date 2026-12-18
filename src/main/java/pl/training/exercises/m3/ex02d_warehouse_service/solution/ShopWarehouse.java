package pl.training.exercises.m3.ex02d_warehouse_service.solution;

import java.util.List;
import java.util.Map;

import pl.training.exercises.m3.ex02d_warehouse_service.WarehouseDesk;

/** Składa klientów magazynu wokół jednego obiektu własnego magazynu; każdy klient widzi tylko swoją rolę. */
public final class ShopWarehouse implements WarehouseDesk {
    private final InMemoryWarehouse own;
    private final StockReservation checkout;
    private final GoodsReceiving goodsIn;
    private final PurchasingPlanner planner;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ShopWarehouse(Map<String, Integer> ownStock, Map<String, Integer> partnerStock) {
        this.own = new InMemoryWarehouse(ownStock);
        this.checkout = own;
        this.goodsIn = own;
        this.planner = new PurchasingPlanner(List.of(own, new DropshipWarehouse(partnerStock)));
    }

    @Override
    public void reserve(String sku, int quantity) {
        checkout.reserve(sku, quantity);
    }

    @Override
    public void receiveDelivery(String sku, int quantity) {
        goodsIn.receiveDelivery(sku, quantity);
    }

    @Override
    public int available(String sku) {
        return own.available(sku);
    }

    @Override
    public List<String> reorderList(int threshold) {
        return planner.reorderList(threshold);
    }
}
