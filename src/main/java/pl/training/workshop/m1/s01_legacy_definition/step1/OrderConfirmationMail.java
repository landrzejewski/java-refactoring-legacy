package pl.training.workshop.m1.s01_legacy_definition.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m1.s01_legacy_definition.CartLine;
import pl.training.workshop.m1.s01_legacy_definition.ConfirmationText;

/**
 * Mail potwierdzający zamówienie. Dopisany przez zespół marketingu, który potrzebował kwoty rabatu w treści
 * i policzył ją sam - druga kopia reguły stałego klienta z {@code OrderTotals}.
 *
 * <p>Krok 1: zgodność obu kopii na granicy 9/10 zamówień pilnuje test {@code loyaltyCopiesAgreeAtBoundary}.
 */
public class OrderConfirmationMail implements ConfirmationText {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderConfirmationMail() {
    }

    @Override
    public String body(String customerName, List<CartLine> lines, int paidOrders) {
        BigDecimal goods = BigDecimal.ZERO;
        for (CartLine line : lines) {
            goods = goods.add(line.netPrice().multiply(BigDecimal.valueOf(line.qty())));
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Dziękujemy, ").append(customerName).append("!\n");
        sb.append("Wartość towarów: ").append(goods).append(" zł\n");
        if (paidOrders > 9) {
            BigDecimal rabat = goods.multiply(new BigDecimal("5")).divide(new BigDecimal("100"))
                    .setScale(2, RoundingMode.HALF_UP);
            sb.append("Rabat stałego klienta (5%): -").append(rabat).append(" zł\n");
        }
        return sb.toString();
    }
}
