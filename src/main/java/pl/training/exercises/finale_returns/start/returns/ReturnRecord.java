package pl.training.exercises.finale_returns.start.returns;

import java.math.BigDecimal;

/** Przyjęty zwrot - to, co dział zwrotów przekazuje dalej (dziś tylko do powiadomień). */
public record ReturnRecord(String returnId, String orderId, String email, String sku, int quantity,
                           BigDecimal refund) {
}
