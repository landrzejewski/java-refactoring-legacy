package pl.training.workshop.m9.s05_bounded_context.step5.warehouse;

/** Produkt w znaczeniu magazynu: jednostka składowania z wagą i lokalizacją. Wewnętrzny model kontekstu. */
record StockItem(String sku, int weightGrams, String location) {
}
