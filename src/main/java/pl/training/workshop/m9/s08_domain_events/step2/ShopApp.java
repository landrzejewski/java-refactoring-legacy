package pl.training.workshop.m9.s08_domain_events.step2;

import java.math.BigDecimal;
import java.time.Clock;

import pl.training.workshop.m9.s08_domain_events.Database;
import pl.training.workshop.m9.s08_domain_events.Mailer;
import pl.training.workshop.m9.s08_domain_events.PaymentGateway;
import pl.training.workshop.m9.s08_domain_events.Shop;
import pl.training.workshop.m9.s08_domain_events.step2.events.DomainEvents;
import pl.training.workshop.m9.s08_domain_events.step2.events.Outbox;
import pl.training.workshop.m9.s08_domain_events.step2.events.OutboxRelay;
import pl.training.workshop.m9.s08_domain_events.step2.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s08_domain_events.step2.notifications.Notifications;
import pl.training.workshop.m9.s08_domain_events.step2.orders.OrderPaid;
import pl.training.workshop.m9.s08_domain_events.step2.orders.OrderShipped;
import pl.training.workshop.m9.s08_domain_events.step2.orders.Orders;
import pl.training.workshop.m9.s08_domain_events.step2.orders.PaymentService;
import pl.training.workshop.m9.s08_domain_events.step2.shipping.Shipping;

/** Składa moduły w aplikację. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class ShopApp implements Shop {
    private final Orders orders;
    private final PaymentService payments;
    private final LoyaltyProgram loyalty;
    private final Shipping shipping;
    private final OutboxRelay relay;

    public ShopApp(Database db, PaymentGateway gateway, Mailer mailer, Clock clock) {
        DomainEvents events = new DomainEvents();
        Outbox outbox = new Outbox(db);
        this.relay = new OutboxRelay(db, outbox, events);
        this.orders = new Orders(db, outbox, clock);
        this.loyalty = new LoyaltyProgram(db);
        this.shipping = new Shipping(db);
        this.payments = new PaymentService(db, orders, gateway, outbox, clock);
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
        relay.deliverPending(); // krok 2: dostarczamy od razu, w tym samym wywołaniu
    }

    @Override
    public void ship(String orderId) {
        orders.ship(orderId);
        relay.deliverPending();
    }

    @Override
    public void deliverPendingEvents() {
        relay.deliverPending(); // ponowienie tego, czego nie udało się dostarczyć od razu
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
