package pl.training.exercises.m9.ex01_store_modules.start;

import pl.training.exercises.m9.ex01_store_modules.StoreApi;
import pl.training.exercises.m9.ex01_store_modules.start.controller.StoreController;
import pl.training.exercises.m9.ex01_store_modules.start.repository.InvoiceRepository;
import pl.training.exercises.m9.ex01_store_modules.start.repository.OrderRepository;
import pl.training.exercises.m9.ex01_store_modules.start.repository.ProductRepository;
import pl.training.exercises.m9.ex01_store_modules.start.service.InvoiceService;
import pl.training.exercises.m9.ex01_store_modules.start.service.OrderService;
import pl.training.exercises.m9.ex01_store_modules.start.service.ProductService;

/** Składa sklep z części. Testy tworzą sklep tylko przez {@link #create()}. */
public final class StoreApplication {

    private StoreApplication() {
    }

    public static StoreApi create() {
        ProductRepository productRepository = new ProductRepository();
        OrderRepository orderRepository = new OrderRepository();
        InvoiceRepository invoiceRepository = new InvoiceRepository();
        return new StoreController(
                new ProductService(productRepository),
                new OrderService(orderRepository, productRepository, invoiceRepository),
                new InvoiceService(invoiceRepository, orderRepository, productRepository));
    }
}
