package pl.training.exercises.m6.ex15b_fulfilment_items;

import java.util.List;

/** Kontrakt ćwiczenia: operacje planowania realizacji koszyka. Nie zmieniaj. */
public interface Fulfilment {
    /** Waga do wysyłki w gramach. */
    int shippingWeight(CartEntry entry);

    /** Kanał realizacji: magazyn, e-mail, kalendarz albo technik. */
    String fulfilmentChannel(CartEntry entry);

    /** Plan realizacji całego koszyka: jedna linia na pozycję i łączna waga. */
    String plan(List<CartEntry> entries);
}
