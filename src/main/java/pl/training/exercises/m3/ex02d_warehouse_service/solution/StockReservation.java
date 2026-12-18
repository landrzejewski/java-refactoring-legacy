package pl.training.exercises.m3.ex02d_warehouse_service.solution;

/** Rola wobec kasy: rezerwacja i zwolnienie towaru (zawsze używane razem). */
public interface StockReservation {
    void reserve(String sku, int quantity);

    void release(String sku, int quantity);
}
