package pl.training.workshop.m9.s00_hidden_coupling.start;

import java.math.BigDecimal;

import pl.training.workshop.m9.s00_hidden_coupling.Database;
import pl.training.workshop.m9.s00_hidden_coupling.PaymentGateway;
import pl.training.workshop.m9.s00_hidden_coupling.Shop;
import pl.training.workshop.m9.s00_hidden_coupling.start.catalog.CatalogService;
import pl.training.workshop.m9.s00_hidden_coupling.start.customers.CustomerService;
import pl.training.workshop.m9.s00_hidden_coupling.start.loyalty.LoyaltyService;
import pl.training.workshop.m9.s00_hidden_coupling.start.orders.OrderService;
import pl.training.workshop.m9.s00_hidden_coupling.start.payments.PaymentService;
import pl.training.workshop.m9.s00_hidden_coupling.start.reports.ReportService;

/**
 * Składa sklep z modułów. Leży w pakiecie głównym wariantu, więc nie należy do żadnego modułu
 * i nie liczy się w analizie zależności.
 *
 * <p>Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora.
 */
public class ShopApp implements Shop {
    private final CatalogService catalog;
    private final CustomerService customers;
    private final OrderService orders;
    private final PaymentService payments;
    private final ReportService reports;

    public ShopApp(Database db, PaymentGateway gateway) {
        this.catalog = new CatalogService(db);
        this.customers = new CustomerService(db);
        this.orders = new OrderService(db, catalog);
        this.payments = new PaymentService(db, gateway, new LoyaltyService(db));
        this.reports = new ReportService(db, catalog);
    }

    @Override
    public void addProduct(String sku, String name, BigDecimal price, BigDecimal taxRate, int stock) {
        catalog.addProduct(sku, name, price, taxRate, stock);
    }

    @Override
    public void registerCustomer(String customerId, String email, boolean loyaltyMember) {
        customers.register(customerId, email, loyaltyMember);
    }

    @Override
    public String placeOrder(String customerId, String sku, int quantity) {
        return orders.placeOrder(customerId, sku, quantity);
    }

    @Override
    public void pay(String orderId) {
        payments.pay(orderId);
    }

    @Override
    public String dailyReport() {
        return reports.dailyReport();
    }
}
