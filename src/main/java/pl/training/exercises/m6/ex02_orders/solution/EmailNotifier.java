package pl.training.exercises.m6.ex02_orders.solution;

import pl.training.exercises.m6.ex02_orders.Mailer;
import pl.training.exercises.m6.ex02_orders.OrderData;
import pl.training.exercises.m6.ex02_orders.OrderStatus;

record EmailNotifier(Mailer mailer) implements OrderListener {

    @Override
    public void onStatusChanged(StatusChange change) {
        OrderData order = change.order();
        String text = switch (change.to()) {
            case PAID -> "Zamowienie " + order.number() + " oplacone: " + order.amount() + " zl";
            case SHIPPED -> "Zamowienie " + order.number() + " wyslane, przesylka " + change.trackingNumber();
            case CANCELLED -> change.from() == OrderStatus.PAID
                    ? "Zamowienie " + order.number() + " anulowane, zwrot " + order.amount() + " zl"
                    : "Zamowienie " + order.number() + " anulowane";
            case RETURNED -> "Zwrot zamowienia " + order.number() + " przyjety, oddamy " + order.amount() + " zl";
            case NEW, DELIVERED -> null;
        };
        if (text != null) {
            mailer.send(order.email(), text);
        }
    }
}
