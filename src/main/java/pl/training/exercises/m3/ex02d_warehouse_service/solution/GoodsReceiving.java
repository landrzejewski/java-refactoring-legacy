package pl.training.exercises.m3.ex02d_warehouse_service.solution;

/** Rola wobec przyjęcia dostaw. */
public interface GoodsReceiving {
    void receiveDelivery(String sku, int quantity);
}
