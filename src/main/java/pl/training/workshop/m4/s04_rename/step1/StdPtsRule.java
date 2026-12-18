package pl.training.workshop.m4.s04_rename.step1;

import java.math.BigDecimal;

import pl.training.workshop.m4.s04_rename.Order;

/**
 * Standardowa reguła: zamówienia od 500 zł dostają podwójne punkty.
 *
 * <p>Nazwa klasy jest zapisana tekstem w konfiguracji ({@code loyalty.points-rule=StdPtsRule}) i ładowana
 * przez {@code Class.forName}. IDE nie widzi tego odwołania.
 */
public class StdPtsRule implements PtsRule {
    @Override
    public int multiplier(Order order) {
        return order.total().compareTo(new BigDecimal("500")) >= 0 ? 2 : 1;
    }
}
