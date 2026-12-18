package pl.training.exercises.m7.ex08_gift_card_contract;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface GiftCardOperations {
    /** Obciąża kartę podarunkową kwotą zakupu. */
    void charge(Money amount);

    Money balance();
}
