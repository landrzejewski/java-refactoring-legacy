package pl.training.exercises.m3.ex02d_warehouse_service;

/** Kontrakt ćwiczenia: kasa, przyjęcie dostaw i zakupy widziane z zewnątrz. Nie zmieniaj. */
public interface WarehouseDesk extends Purchasing {
    /** Kasa: rezerwuje towar; brak towaru - {@code IllegalStateException("insufficient stock for <sku>: <jest> < <chcemy>")}. */
    void reserve(String sku, int quantity);

    /** Przyjęcie dostawy do własnego magazynu. */
    void receiveDelivery(String sku, int quantity);

    int available(String sku);
}
