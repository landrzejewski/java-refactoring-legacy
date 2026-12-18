package pl.training.workshop.m9.s08_domain_events.start;

import java.math.BigDecimal;
import java.time.Clock;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.Mailer;
import pl.training.workshop.m9.s08_domain_events.PaymentGateway;
import pl.training.workshop.m9.s08_domain_events.Shop;
import pl.training.workshop.m9.s08_domain_events.start.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s08_domain_events.start.notifications.Notifications;
import pl.training.workshop.m9.s08_domain_events.start.orders.Orders;
import pl.training.workshop.m9.s08_domain_events.start.orders.PaymentService;
import pl.training.workshop.m9.s08_domain_events.start.shipping.Shipping;

/** Składa moduły w aplikację. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShopApp implements Shop {
    private final Orders orders;
    private final PaymentService payments;
    private final LoyaltyProgram loyalty;
    private final Shipping shipping;

    public ShopApp(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        Notifications notifications = new Notifications(mailer);
        this.orders = new Orders(db, notifications);
        this.loyalty = new LoyaltyProgram(db, orders);
        this.shipping = new Shipping(db);
        this.payments = new PaymentService(orders, gateway, loyalty, shipping, notifications, clock);
    }

    @Override
    public void placeOrder(String orderId, String customerId, BigDecimal total) {
        orders.place(orderId, customerId, total);
    }

    @Override
    public void pay(String orderId) {
        payments.pay(orderId);
    }

    @Override
    public void ship(String orderId) {
        orders.ship(orderId);
    }

    @Override
    public void deliverPendingEvents() {
        // brak skrzynki nadawczej: wszystkie skutki płatności wykonują się od razu w pay()
    }

    @Override
    public String orderStatus(String orderId) {
        return orders.find(orderId).status();
    }

    @Override
    public int points(String customerId) {
        return loyalty.balance(customerId);
    }

    @Override
    public int shipmentsScheduled(String orderId) {
        return shipping.scheduledFor(orderId);
    }
}
