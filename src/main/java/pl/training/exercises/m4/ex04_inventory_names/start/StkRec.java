package pl.training.exercises.m4.ex04_inventory_names.start;

/** Wiersz stanu magazynowego. Eksportowany przez {@code CsvExport}: nazwy pól to nazwy kolumn. */
class StkRec {
    String sku;
    int qty;

    StkRec(String sku) {
        this.sku = sku;
    }
}
