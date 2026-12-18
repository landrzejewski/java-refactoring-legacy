package pl.training.workshop.m7.s10_god_class;

/**
 * Kontrakt sceny: publiczne operacje {@code ShopManager}, przez które testy rozmawiają z każdym wariantem.
 * To dokładnie interfejs publiczny klasy legacy - po każdym kroku podziału ma pozostać bez zmian
 * (klasa pierwotna zostaje fasadą, slajd 7.10). Nie zmieniaj.
 */
public interface Shop {
    void addProduct(String sku, String name, double price, int category, int stock);

    void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount);

    String placeOrder(String customerId, String[] skus, int[] qty, boolean express, boolean gift);

    String pay(String orderId, String card);

    String ship(String orderId);

    String cancel(String orderId, String card);

    double returnItem(String orderId, String sku, int qty, int daysSinceDelivery, String card);

    String issueInvoice(String orderId);

    String dailyReport();

    int points(String customerId);
}
