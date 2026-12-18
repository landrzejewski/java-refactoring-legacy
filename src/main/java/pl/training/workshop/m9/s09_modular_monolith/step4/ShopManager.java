package pl.training.workshop.m9.s09_modular_monolith.step4;

import java.time.Clock;
import java.util.Arrays;
import java.util.List;

import pl.training.workshop.m9.s09_modular_monolith.ShopOperations;
import pl.training.workshop.m9.s09_modular_monolith.step4.catalog.CatalogService;
import pl.training.workshop.m9.s09_modular_monolith.step4.common.DomainEvents;
import pl.training.workshop.m9.s09_modular_monolith.step4.common.LegacyDb;
import pl.training.workshop.m9.s09_modular_monolith.step4.common.LegacyMailer;
import pl.training.workshop.m9.s09_modular_monolith.step4.common.LegacyPaymentGateway;
import pl.training.workshop.m9.s09_modular_monolith.step4.customers.CustomerService;
import pl.training.workshop.m9.s09_modular_monolith.step4.invoicing.InvoiceService;
import pl.training.workshop.m9.s09_modular_monolith.step4.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s09_modular_monolith.step4.orders.OrderService;
import pl.training.workshop.m9.s09_modular_monolith.step4.orders.ReturnService;
import pl.training.workshop.m9.s09_modular_monolith.step4.reporting.ReportService;

/**
 * Krok 4 (ochrona granic): wnętrze modułu lojalności jest ukryte, a dozwolone zależności między modułami
 * zapisuje test architektury z zapadką ({@code Step4Test}). {@code ShopManager} składa moduły.
 *
 * <p>Punkt wejścia testów: konstruktor {@code ShopManager(Clock)} i {@link #resetAll()} - nie zmieniaj ich.
 */
public class ShopManager implements ShopOperations {
    private final CatalogService catalog = new CatalogService();
    private final CustomerService customers = new CustomerService();
    private final DomainEvents events = new DomainEvents();
    private final LoyaltyProgram loyalty = new LoyaltyProgram(customers, events);
    private final OrderService orders;
    private final ReturnService returns;
    private final InvoiceService invoicing;
    private final ReportService reporting;

    public ShopManager(Clock clock) {
        orders = new OrderService(clock, events);
        returns = new ReturnService(events);
        invoicing = new InvoiceService(clock);
        reporting = new ReportService(clock);
    }

    /** Czyści statyczny stan (tabele, pocztę, bramkę). Używane przez testy. */
    public static void resetAll() {
        LegacyDb.reset();
        LegacyMailer.reset();
        LegacyPaymentGateway.reset();
    }

    @Override
    public void addProduct(String sku, String name, double price, int category, int stock) {
        catalog.addProduct(sku, name, price, category, stock);
    }

    @Override
    public void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount) {
        customers.registerCustomer(id, name, email, phone, type, ordersCount);
    }

    @Override
    public String placeOrder(String customerId, String[] skus, int[] qty, boolean express, boolean gift) {
        return orders.placeOrder(customerId, skus, qty, express, gift);
    }

    @Override
    public String pay(String orderId, String card) {
        return orders.pay(orderId, card);
    }

    @Override
    public String ship(String orderId) {
        return orders.ship(orderId);
    }

    @Override
    public String cancel(String orderId, String card) {
        return orders.cancel(orderId, card);
    }

    @Override
    public double returnItem(String orderId, String sku, int qty, int daysSinceDelivery, String card) {
        return returns.returnItem(orderId, sku, qty, daysSinceDelivery, card);
    }

    @Override
    public String issueInvoice(String orderId) {
        return invoicing.issueInvoice(orderId);
    }

    @Override
    public String dailyReport() {
        return reporting.dailyReport();
    }

    @Override
    public int points(String customerId) {
        return loyalty.points(customerId);
    }

    @Override
    public List<String> mailbox() {
        return List.copyOf(LegacyMailer.SENT);
    }

    @Override
    public List<String> gatewayLog() {
        return List.copyOf(LegacyPaymentGateway.LOG);
    }

    @Override
    public List<String> audit() {
        return List.copyOf(LegacyDb.AUDIT);
    }

    @Override
    public List<String> products() {
        return LegacyDb.PRODUCTS.values().stream().map(Arrays::toString).toList();
    }

    @Override
    public List<String> invoices() {
        return LegacyDb.INVOICES.values().stream().map(Arrays::toString).toList();
    }
}
