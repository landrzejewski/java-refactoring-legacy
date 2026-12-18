package pl.training.exercises.m4.ex04_inventory_names.solution;

import pl.training.exercises.m4.ex04_inventory_names.CsvColumn;

/**
 * Wiersz stanu magazynowego. Klasa pakietowa, więc jej nazwę wolno było zmienić bez okresu przejściowego.
 * Pole {@code quantity} zachowuje w CSV kolumnę {@code qty}, bo hurtownia danych czyta kolumny po nazwie.
 */
class StockRecord {
    String sku;
    @CsvColumn("qty")
    int quantity;

    StockRecord(String sku) {
        this.sku = sku;
    }
}
