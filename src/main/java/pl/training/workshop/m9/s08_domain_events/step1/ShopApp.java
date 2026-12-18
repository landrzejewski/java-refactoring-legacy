package pl.training.workshop.m9.s08_domain_events.step1;

import java.math.BigDecimal;
import java.time.Clock;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.Mailer;
import pl.training.workshop.m9.s08_domain_events.PaymentGateway;
import pl.training.workshop.m9.s08_domain_events.Shop;
import pl.training.workshop.m9.s08_domain_events.step1.events.DomainEvents;
import pl.training.workshop.m9.s08_domain_events.step1.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s08_domain_events.step1.notifications.Notifications;
import pl.training.workshop.m9.s08_domain_events.step1.orders.OrderPaid;
import pl.training.workshop.m9.s08_domain_events.step1.orders.OrderShipped;
import pl.training.workshop.m9.s08_domain_events.step1.orders.Orders;
import pl.training.workshop.m9.s08_domain_events.step1.orders.PaymentService;
import pl.training.workshop.m9.s08_domain_events.step1.shipping.Shipping;

/** Składa moduły w aplikację. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShopApp implements Shop {
    private final Orders orders;
    private final PaymentService payments;
    private final LoyaltyProgram loyalty;
    private final Shipping shipping;

    public ShopApp(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        DomainEvents events = new DomainEvents();
        this.orders = new Orders(db, events, clock);
        this.loyalty = new LoyaltyProgram(db);
        this.shipping = new Shipping(db);
        this.payments = new PaymentService(orders, gateway, events, clock);
        Notifications notifications = new Notifications(mailer);
        // odbiorcy rejestrują się sami; nowy odbiorca to nowa linia tutaj, a nie zmiana w module zamówień
        events.subscribe(OrderPaid.class, loyalty::on);
        events.subscribe(OrderPaid.class, shipping::on);
        events.subscribe(OrderPaid.class, notifications::on);
        events.subscribe(OrderShipped.class, notifications::on);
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
