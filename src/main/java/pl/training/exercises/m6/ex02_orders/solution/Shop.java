package pl.training.exercises.m6.ex02_orders.solution;

import pl.training.exercises.m6.ex02_orders.AuditLog;
import pl.training.exercises.m6.ex02_orders.Mailer;
import pl.training.exercises.m6.ex02_orders.OrderData;
import pl.training.exercises.m6.ex02_orders.OrderDesk;
import pl.training.exercises.m6.ex02_orders.ShopOrder;
import pl.training.exercises.m6.ex02_orders.SmsGateway;

/** Korzeń kompozycji: tutaj, i tylko tutaj, decydujemy, kto i w jakiej kolejności słucha zmian statusu. */
public class Shop implements OrderDesk {

    private final Mailer mailer;
    private final SmsGateway sms;
    private final AuditLog audit;

    public Shop(Mailer mailer, SmsGateway sms, AuditLog audit) {
        this.mailer = mailer;
        this.sms = sms;
        this.audit = audit;
    }

    @Override
    public ShopOrder open(OrderData data) {
        Order order = new Order(data);
        order.subscribe(new EmailNotifier(mailer));
        order.subscribe(new SmsNotifier(sms));
        order.subscribe(new AuditTrail(audit));
        return order;
    }
}
