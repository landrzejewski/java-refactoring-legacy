package pl.training.exercises.m3.ex02d_warehouse_service;

import java.util.List;

/** Dział zakupów: lista produktów do domówienia. Kontrakt ćwiczenia - nie zmieniaj. */
public interface Purchasing {
    /** Produkty ze stanem poniżej progu: najpierw z własnego magazynu, potem od partnera dropshipping. */
    List<String> reorderList(int threshold);
}
