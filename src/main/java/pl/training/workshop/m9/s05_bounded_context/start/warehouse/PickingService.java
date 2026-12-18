package pl.training.workshop.m9.s05_bounded_context.start.warehouse;

import pl.training.workshop.m9.s05_bounded_context.start.shared.Product;
import pl.training.workshop.m9.s05_bounded_context.start.shared.ProductRepository;

/** Magazyn: potrzebuje tylko wagi i lokalizacji, ale dostaje cały produkt wszystkich działów. */
public class PickingService {
    private final ProductRepository products;

    public PickingService(ProductRepository products) {
        this.products = products;
    }

    public String label(String sku) {
        Product product = products.find(sku);
        return sku + " @ " + product.getLocation() + " (" + product.getWeightGrams() + " g)";
    }
}
