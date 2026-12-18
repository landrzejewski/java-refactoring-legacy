package pl.training.exercises.m4.ex01_shipping_label;

/** Kontrakt ćwiczenia: drukuje etykietę i zwraca liczbę paczek na etykiecie zbiorczej. Nie zmieniaj. */
public interface LabelPrinting {
    int print(Shipment shipment);
}
