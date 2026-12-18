package pl.training.workshop.m6.s07_state.step4;

import java.math.BigDecimal;

import pl.training.workshop.m6.s07_state.OrderOperations;
import pl.training.workshop.m6.s07_state.OrderStatus;
import pl.training.workshop.m6.s07_state.Payments;

/**
 * Krok 4: {@code cancel} przeniesione - wzorzec Stan jest kompletny.
 *
 * <p>Role: {@code Order} to Kontekst (Context) - trzyma dane i bieżący stan, a każdą operację przekazuje
 * stanowi. Wartości {@code OrderState} to stany konkretne (Concrete State) - każda nadpisuje tylko dozwolone
 * przejścia i sama wskazuje następny stan. Tabelę przejść ze slajdu 6.7 da się teraz przeczytać z kodu
 * {@code OrderState}: NEW pozwala na pay i cancel, PAID na ship i cancel, SHIPPED i CANCELLED na nic.
 *
 * <p>Kiedy to przesada: przy dwóch stanach i jednej operacji zwykły warunek jest czytelniejszy niż osobne
 * klasy stanów (slajd „Stan a Strategia”).
 */
public class Order implements OrderOperations {
    private final String id;
    private final BigDecimal total;
    private final Payments payments;
    private OrderState state = OrderState.NEW;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, BigDecimal total, Payments payments) {
        this.id = id;
        this.total = total;
        this.payments = payments;
    }

    @Override
    public void pay() {
        state = state.pay(this);
    }

    @Override
    public void ship() {
        state = state.ship(this);
    }

    @Override
    public void cancel() {
        state = state.cancel(this);
    }

    @Override
    public OrderStatus status() {
        return state.status();
    }

    // Operacje, których stany potrzebują od kontekstu. Pakietowe: widzą je stany, nie klienci zamówienia.
    void charge() {
        payments.charge(id, total);
    }

    void refund() {
        payments.refund(id);
    }
}
