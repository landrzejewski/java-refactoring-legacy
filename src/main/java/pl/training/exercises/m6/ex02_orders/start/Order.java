package pl.training.exercises.m6.ex02_orders.start;

import pl.training.exercises.m6.ex02_orders.AuditLog;
import pl.training.exercises.m6.ex02_orders.Mailer;
import pl.training.exercises.m6.ex02_orders.OrderData;
import pl.training.exercises.m6.ex02_orders.OrderStatus;
import pl.training.exercises.m6.ex02_orders.ShopOrder;
import pl.training.exercises.m6.ex02_orders.SmsGateway;

public class Order implements ShopOrder {

    private final OrderData data;
    private final Mailer mailer;
    private final SmsGateway sms;
    private final AuditLog audit;
    private OrderStatus status = OrderStatus.NEW;
    private String trackingNumber;

    public Order(OrderData data, Mailer mailer, SmsGateway sms, AuditLog audit) {
        this.data = data;
        this.mailer = mailer;
        this.sms = sms;
        this.audit = audit;
    }

    @Override
    public OrderStatus status() {
        return status;
    }

    @Override
    public void pay() {
        if (status == OrderStatus.NEW) {
            status = OrderStatus.PAID;
            mailer.send(data.email(), "Zamowienie " + data.number() + " oplacone: " + data.amount() + " zl");
            audit.record(data.number() + " NEW -> PAID");
        } else {
            throw new IllegalStateException("Zamowienie " + data.number() + ": nie mozna oplacic w stanie " + status);
        }
    }

    @Override
    public void ship(String trackingNumber) {
        if (status != OrderStatus.PAID) {
            throw new IllegalStateException("Zamowienie " + data.number() + ": nie mozna wyslac w stanie " + status);
        }
        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException("Brak numeru przesylki");
        }
        this.trackingNumber = trackingNumber;
        status = OrderStatus.SHIPPED;
        mailer.send(data.email(), "Zamowienie " + data.number() + " wyslane, przesylka " + this.trackingNumber);
        if (data.phone() != null && !data.phone().isBlank()) {
            sms.send(data.phone(), "Zamowienie " + data.number() + " w drodze: " + this.trackingNumber);
        }
        audit.record(data.number() + " PAID -> SHIPPED");
    }

    @Override
    public void deliver() {
        if (status == OrderStatus.SHIPPED) {
            status = OrderStatus.DELIVERED;
            if (data.phone() != null && !data.phone().isBlank()) {
                sms.send(data.phone(), "Zamowienie " + data.number() + " dostarczone");
            }
            audit.record(data.number() + " SHIPPED -> DELIVERED");
        } else if (status == OrderStatus.DELIVERED) {
            return;
        } else {
            throw new IllegalStateException("Zamowienie " + data.number() + ": nie mozna dostarczyc w stanie " + status);
        }
    }

    @Override
    public void cancel() {
        if (status == OrderStatus.NEW) {
            status = OrderStatus.CANCELLED;
            mailer.send(data.email(), "Zamowienie " + data.number() + " anulowane");
            audit.record(data.number() + " NEW -> CANCELLED");
        } else if (status == OrderStatus.PAID) {
            status = OrderStatus.CANCELLED;
            mailer.send(data.email(), "Zamowienie " + data.number() + " anulowane, zwrot " + data.amount() + " zl");
            audit.record(data.number() + " PAID -> CANCELLED");
        } else {
            throw new IllegalStateException("Zamowienie " + data.number() + ": nie mozna anulowac w stanie " + status);
        }
    }

    @Override
    public void returnGoods() {
        if (status != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Zamowienie " + data.number() + ": nie mozna zwrocic w stanie " + status);
        }
        status = OrderStatus.RETURNED;
        mailer.send(data.email(), "Zwrot zamowienia " + data.number() + " przyjety, oddamy " + data.amount() + " zl");
        audit.record(data.number() + " DELIVERED -> RETURNED");
    }
}
