package pl.training.workshop.m6.s07_state.step3;

import pl.training.workshop.m6.s07_state.OrderStatus;

/** Stany zamówienia. Operacja domyślnie zgłasza błąd - pusta metoda zmieniłaby zachowanie (slajd 6.7). */
enum OrderState {
    NEW {
        @Override
        OrderState pay(Order order) {
            order.charge(); // najpierw bramka: wyjątek przerywa przejście, zamówienie zostaje NEW
            return PAID;
        }
    },
    PAID {
        @Override
        OrderState ship(Order order) {
            return SHIPPED;
        }
    },
    SHIPPED, CANCELLED;

    OrderState pay(Order order) {
        throw invalid("pay");
    }

    OrderState ship(Order order) {
        throw invalid("ship");
    }

    OrderState cancel(Order order) {
        throw invalid("cancel");
    }

    /** Etap w trwałym formacie - nazwy wartości są takie same jak w {@link OrderStatus}. */
    OrderStatus status() {
        return OrderStatus.valueOf(name());
    }

    // komunikat identyczny jak w start: należy do zachowania obserwowalnego
    private IllegalStateException invalid(String operation) {
        return new IllegalStateException("cannot " + operation + " order in state " + this);
    }
}
