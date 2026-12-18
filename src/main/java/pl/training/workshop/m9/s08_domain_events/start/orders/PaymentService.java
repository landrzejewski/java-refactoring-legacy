package pl.training.workshop.m9.s08_domain_events.start.orders;

import java.time.Clock;

import pl.training.workshop.m9.s08_domain_events.PaymentGateway;
import pl.training.workshop.m9.s08_domain_events.start.loyalty.LoyaltyProgram;
import pl.training.workshop.m9.s08_domain_events.start.notifications.Notifications;
import pl.training.workshop.m9.s08_domain_events.start.shipping.Shipping;

/**
 * Start: płatność woła synchronicznie każdy zainteresowany moduł. Moduł zamówień musi znać ich wszystkich,
 * a niezawodność płatności to w przybliżeniu iloczyn niezawodności wołanych modułów (slajd 9.8).
 */
public class PaymentService {
    private final Orders orders;
    private final PaymentGateway gateway;
    private final LoyaltyProgram loyalty;
    private final Shipping shipping;
    private final Notifications notifications;
    private final Clock clock;

    public PaymentService(Orders orders, PaymentGateway gateway, LoyaltyProgram loyalty, Shipping shipping,
                          Notifications notifications, Clock clock) {
        this.orders = orders;
        this.gateway = gateway;
        this.loyalty = loyalty;
        this.shipping = shipping;
        this.notifications = notifications;
        this.clock = clock;
    }

    public void pay(String orderId) {
        OrderView order = orders.find(orderId);
        gateway.charge(orderId, order.total());
        loyalty.awardFor(orderId); // wyjątek tutaj: karta obciążona, zamówienie nieopłacone
        orders.markPaid(orderId, clock.instant());
        shipping.schedule(orderId);
        notifications.orderPaid(order.customerId(), orderId);
    }
}
