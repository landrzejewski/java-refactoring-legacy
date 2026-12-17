package pl.training.exercises.m6.ex02_orders.solution;

import pl.training.exercises.m6.ex02_orders.OrderData;
import pl.training.exercises.m6.ex02_orders.SmsGateway;

record SmsNotifier(SmsGateway sms) implements OrderListener {

    @Override
    public void onStatusChanged(StatusChange change) {
        OrderData order = change.order();
        if (order.phone() == null || order.phone().isBlank()) {
            return;
        }
        String text = switch (change.to()) {
            case SHIPPED -> "Zamowienie " + order.number() + " w drodze: " + change.trackingNumber();
            case DELIVERED -> "Zamowienie " + order.number() + " dostarczone";
            case NEW, PAID, CANCELLED, RETURNED -> null;
        };
        if (text != null) {
            sms.send(order.phone(), text);
        }
    }
}
