package pl.training.workshop.m7.s15_behaviourvector.start;

import pl.training.workshop.shared.Money;

/**
 * Statyczny terminal płatniczy. Karty kończące się na 0000 są odrzucane.
 *
 * Rola w scenie: obciążenie karty to efekt uboczny, którego test nie widzi, dopóki wywołanie
 * jest statyczne. Klasa jest taka sama w start i każdym kroku; od kroku 3 produkcja
 * podstawia CardTerminal::charge jako PaymentGateway.
 */
public final class CardTerminal {
    private CardTerminal() {
    }

    public static boolean charge(String card, Money amount) {
        return !card.endsWith("0000");
    }
}
