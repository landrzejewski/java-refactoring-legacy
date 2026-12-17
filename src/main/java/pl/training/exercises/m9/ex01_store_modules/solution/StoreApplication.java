package pl.training.exercises.m9.ex01_store_modules.solution;

import pl.training.exercises.m9.ex01_store_modules.StoreApi;
import pl.training.exercises.m9.ex01_store_modules.solution.catalog.Catalog;
import pl.training.exercises.m9.ex01_store_modules.solution.invoicing.Invoicing;
import pl.training.exercises.m9.ex01_store_modules.solution.ordering.Ordering;

/** Składa sklep z modułów. Każdy moduł sam tworzy swoje wnętrze; tu łączymy tylko fasady. */
public final class StoreApplication {

    private StoreApplication() {
    }

    public static StoreApi create() {
        Catalog catalog = new Catalog();
        Ordering ordering = new Ordering(catalog);
        Invoicing invoicing = new Invoicing(ordering);
        return new StoreController(catalog, ordering, invoicing);
    }
}
