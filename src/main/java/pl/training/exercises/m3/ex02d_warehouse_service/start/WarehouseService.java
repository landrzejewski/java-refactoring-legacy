package pl.training.exercises.m3.ex02d_warehouse_service.start;

import java.util.List;

/** Gruby interfejs magazynu: kasa, zakupy i przyjęcie dostaw zależą od wszystkich czterech metod. */
public interface WarehouseService {
    void reserve(String sku, int quantity);

    void release(String sku, int quantity);

    /** Produkty ze stanem poniżej progu, posortowane: {@code "SKU (n szt.)"}. */
    List<String> lowStock(int threshold);

    void receiveDelivery(String sku, int quantity);
}
