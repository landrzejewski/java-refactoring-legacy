package pl.training.workshop.m6.s19_visitor.step2;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: wszystkie operacje jako odwiedzający - w kodzie nie ma już {@code instanceof}.
 *
 * <p>Co się zmieniło względem kroku 1: {@code amount}, {@code vat} i {@code vatOf} przeniosły
 * się do {@link AmountVisitor} i {@link VatVisitor}. Drukarka tylko sumuje wyniki odwiedzających.
 *
 * <p>To pierwsza kompletna forma docelowa. Pozycja bez obsługi to teraz błąd kompilacji, a nie
 * wyjątek na kasie. Koszt: metody {@code accept} w każdej pozycji i interfejs, który trzeba
 * zmieniać razem z listą rodzajów. Kiedy Visitor to przesada: rodzaje pozycji często dochodzą,
 * a operacji jest mało - wtedy lepsze są metody polimorficzne w samych pozycjach.
 */
public final class ReceiptPrinter {
    private final ReceiptLineVisitor lines = new ReceiptLineVisitor();
    private final AmountVisitor amounts = new AmountVisitor();
    private final VatVisitor vats = new VatVisitor();

    public String print(List<OrderItem> items) {
        StringBuilder text = new StringBuilder();
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (OrderItem item : items) {
            text.append(item.accept(lines)).append('\n');
            total = total.plus(item.accept(amounts));
            vat = vat.plus(item.accept(vats));
        }
        return text.append("Razem: ").append(total.max(Money.ZERO)).append('\n')
                .append("VAT: ").append(vat).append('\n').toString();
    }
}
