package pl.training.exercises.m7.ex05_packing_slip;

import java.util.List;

/** Wydruk listy kompletacyjnej dla magazyniera. Kontrakt ćwiczenia - nie zmieniaj. */
public interface SlipPrinter {
    String print(String orderId, List<PickItem> items);
}
