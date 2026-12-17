package pl.training.exercises.m6.ex02_orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Cykl życia zamówienia i powiadomienia. Te same testy uruchamia {@link OrderTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu: {@link OrderDesk}, {@link ShopOrder} i atrap {@link Mailer}, {@link SmsGateway},
 * {@link AuditLog}. Wszystkie atrapy dopisują do jednej listy {@code sent}, więc testy widzą także kolejność powiadomień.
 */
abstract class OrderContract {

    private static final String PHONE = "600100200";

    /** Wszystkie wysłane powiadomienia, w kolejności wysłania. */
    private final List<String> sent = new ArrayList<>();
    private boolean smsGatewayDown;

    protected abstract OrderDesk desk(Mailer mailer, SmsGateway sms, AuditLog audit);

    private ShopOrder open(String phone) {
        OrderDesk desk = desk(
                (email, text) -> sent.add("EMAIL " + email + ": " + text),
                (number, text) -> {
                    if (smsGatewayDown) {
                        throw new IllegalStateException("bramka SMS nie odpowiada");
                    }
                    sent.add("SMS " + number + ": " + text);
                },
                entry -> sent.add("AUDIT " + entry));
        return desk.open(new OrderData("Z/17", "ola@example.com", phone, new BigDecimal("249.90")));
    }

    private ShopOrder open() {
        return open(PHONE);
    }

    @Test
    void newOrderStartsAsNewWithoutNotifications() {
        assertEquals(OrderStatus.NEW, open().status());
        assertEquals(List.of(), sent);
    }

    @Test
    void wholeLifecycleSendsNotificationsInOrder() {
        ShopOrder order = open();

        order.pay();
        order.ship("KS-123456");
        order.deliver();
        order.returnGoods();

        assertEquals(OrderStatus.RETURNED, order.status());
        assertEquals(List.of(
                "EMAIL ola@example.com: Zamowienie Z/17 oplacone: 249.90 zl",
                "AUDIT Z/17 NEW -> PAID",
                "EMAIL ola@example.com: Zamowienie Z/17 wyslane, przesylka KS-123456",
                "SMS 600100200: Zamowienie Z/17 w drodze: KS-123456",
                "AUDIT Z/17 PAID -> SHIPPED",
                "SMS 600100200: Zamowienie Z/17 dostarczone",
                "AUDIT Z/17 SHIPPED -> DELIVERED",
                "EMAIL ola@example.com: Zwrot zamowienia Z/17 przyjety, oddamy 249.90 zl",
                "AUDIT Z/17 DELIVERED -> RETURNED"), sent);
    }

    @Test
    void cancellingNewOrderSendsNoRefund() {
        ShopOrder order = open();

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.status());
        assertEquals(List.of(
                "EMAIL ola@example.com: Zamowienie Z/17 anulowane",
                "AUDIT Z/17 NEW -> CANCELLED"), sent);
    }

    @Test
    void cancellingPaidOrderAnnouncesRefund() {
        ShopOrder order = open();
        order.pay();
        sent.clear();

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.status());
        assertEquals(List.of(
                "EMAIL ola@example.com: Zamowienie Z/17 anulowane, zwrot 249.90 zl",
                "AUDIT Z/17 PAID -> CANCELLED"), sent);
    }

    @ParameterizedTest(name = "telefon \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void withoutPhoneNoSmsIsSent(String phone) {
        ShopOrder order = open(phone);

        order.pay();
        order.ship("KS-1");
        order.deliver();

        assertEquals(OrderStatus.DELIVERED, order.status());
        assertEquals(List.of(
                "EMAIL ola@example.com: Zamowienie Z/17 oplacone: 249.90 zl",
                "AUDIT Z/17 NEW -> PAID",
                "EMAIL ola@example.com: Zamowienie Z/17 wyslane, przesylka KS-1",
                "AUDIT Z/17 PAID -> SHIPPED",
                "AUDIT Z/17 SHIPPED -> DELIVERED"), sent);
    }

    @Test
    void secondDeliveryConfirmationIsIgnored() {
        ShopOrder order = inStatus(OrderStatus.DELIVERED);
        sent.clear();

        order.deliver();

        assertEquals(OrderStatus.DELIVERED, order.status());
        assertEquals(List.of(), sent);
    }

    @ParameterizedTest(name = "numer przesylki \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void shippingNeedsTrackingNumber(String trackingNumber) {
        ShopOrder order = inStatus(OrderStatus.PAID);
        sent.clear();

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> order.ship(trackingNumber));

        assertEquals("Brak numeru przesylki", error.getMessage());
        assertEquals(OrderStatus.PAID, order.status());
        assertEquals(List.of(), sent);
    }

    @Test
    void statusIsCheckedBeforeTrackingNumber() {
        ShopOrder order = open();

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> order.ship(""));

        assertEquals("Zamowienie Z/17: nie mozna wyslac w stanie NEW", error.getMessage());
    }

    /** Tabela przejść: każda para (status, operacja) spoza ścieżek z testów powyżej jest niedozwolona. */
    @ParameterizedTest(name = "{0} + {1} -> blad")
    @CsvSource({
            "NEW,       ship,    wyslac",
            "NEW,       deliver, dostarczyc",
            "NEW,       return,  zwrocic",
            "PAID,      pay,     oplacic",
            "PAID,      deliver, dostarczyc",
            "PAID,      return,  zwrocic",
            "SHIPPED,   pay,     oplacic",
            "SHIPPED,   ship,    wyslac",
            "SHIPPED,   cancel,  anulowac",
            "SHIPPED,   return,  zwrocic",
            "DELIVERED, pay,     oplacic",
            "DELIVERED, ship,    wyslac",
            "DELIVERED, cancel,  anulowac",
            "CANCELLED, pay,     oplacic",
            "CANCELLED, ship,    wyslac",
            "CANCELLED, deliver, dostarczyc",
            "CANCELLED, cancel,  anulowac",
            "CANCELLED, return,  zwrocic",
            "RETURNED,  pay,     oplacic",
            "RETURNED,  ship,    wyslac",
            "RETURNED,  deliver, dostarczyc",
            "RETURNED,  cancel,  anulowac",
            "RETURNED,  return,  zwrocic"})
    void operationNotAllowedInStatusChangesNothing(OrderStatus status, String operation, String verb) {
        ShopOrder order = inStatus(status);
        sent.clear();

        IllegalStateException error = assertThrows(IllegalStateException.class, () -> perform(order, operation));

        assertEquals("Zamowienie Z/17: nie mozna " + verb + " w stanie " + status, error.getMessage());
        assertEquals(status, order.status());
        assertEquals(List.of(), sent);
    }

    @Test
    void statusChangesBeforeNotificationsAndFailedSmsStopsTheRest() {
        ShopOrder order = inStatus(OrderStatus.PAID);
        sent.clear();
        smsGatewayDown = true;

        assertThrows(IllegalStateException.class, () -> order.ship("KS-9"));

        assertEquals(OrderStatus.SHIPPED, order.status());
        assertEquals(List.of("EMAIL ola@example.com: Zamowienie Z/17 wyslane, przesylka KS-9"), sent);
    }

    private ShopOrder inStatus(OrderStatus status) {
        ShopOrder order = open();
        switch (status) {
            case NEW -> { }
            case PAID -> order.pay();
            case SHIPPED -> {
                order.pay();
                order.ship("KS-1");
            }
            case DELIVERED -> {
                order.pay();
                order.ship("KS-1");
                order.deliver();
            }
            case CANCELLED -> order.cancel();
            case RETURNED -> {
                order.pay();
                order.ship("KS-1");
                order.deliver();
                order.returnGoods();
            }
        }
        assertEquals(status, order.status());
        return order;
    }

    private static void perform(ShopOrder order, String operation) {
        switch (operation) {
            case "pay" -> order.pay();
            case "ship" -> order.ship("KS-2");
            case "deliver" -> order.deliver();
            case "cancel" -> order.cancel();
            case "return" -> order.returnGoods();
            default -> throw new IllegalArgumentException(operation);
        }
    }
}
