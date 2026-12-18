package pl.training.exercises.finale_returns;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import pl.training.exercises.finale_returns.start.ShopDatabase;
import pl.training.exercises.finale_returns.start.notifications.Notifier;
import pl.training.exercises.finale_returns.start.orders.OrderLineInput;
import pl.training.exercises.finale_returns.start.orders.OrderService;
import pl.training.exercises.finale_returns.start.payments.RefundGateway;
import pl.training.exercises.finale_returns.start.returns.ReturnService;

/**
 * Wspólne przygotowanie testów ćwiczenia końcowego: stała data, czyste tabele i skrzynki.
 *
 * <p>To jedyne miejsce testów, które zna statyczny stan kodu start. Gdy wprowadzisz szwy (zegar
 * i bramka w konstruktorze, odbiorcy zdarzeń), zmień TYLKO tę klasę - golden master ma zostać ten sam.
 */
final class ReturnsFixture {
    /** „Dziś” we wszystkich testach: 31 marca 2026. */
    static final LocalDate TODAY = LocalDate.of(2026, 3, 31);
    static final Clock CLOCK = Clock.fixed(Instant.parse("2026-03-31T10:00:00Z"), ZoneOffset.UTC);

    private ReturnsFixture() {
    }

    static void reset() {
        ShopDatabase.reset();
        RefundGateway.reset();
        Notifier.reset();
        ReturnService.clock = CLOCK;
    }

    static void restoreClock() {
        ReturnService.clock = Clock.systemDefaultZone();
    }

    /** Opłacone i doręczone {@code daysAgo} dni temu zamówienie. */
    static void deliveredOrder(String orderId, String email, int daysAgo, OrderLineInput... lines) {
        var orders = new OrderService();
        orders.registerPaid(orderId, email, "card-" + orderId, List.of(lines));
        orders.markDelivered(orderId, TODAY.minusDays(daysAgo));
    }

    static OrderLineInput line(String sku, int quantity, String unitPrice) {
        return new OrderLineInput(sku, quantity, new BigDecimal(unitPrice));
    }

    static List<String> refunds() {
        return List.copyOf(RefundGateway.LOG);
    }

    static List<String> emails() {
        return List.copyOf(Notifier.SENT);
    }

    static List<String> audit() {
        return List.copyOf(ShopDatabase.AUDIT);
    }
}
