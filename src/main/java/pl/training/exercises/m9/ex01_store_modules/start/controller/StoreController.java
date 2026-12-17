package pl.training.exercises.m9.ex01_store_modules.start.controller;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m9.ex01_store_modules.OrderLine;
import pl.training.exercises.m9.ex01_store_modules.StoreApi;
import pl.training.exercises.m9.ex01_store_modules.start.service.InvoiceService;
import pl.training.exercises.m9.ex01_store_modules.start.service.OrderService;
import pl.training.exercises.m9.ex01_store_modules.start.service.ProductService;

public class StoreController implements StoreApi {

    private final ProductService productService;
    private final OrderService orderService;
    private final InvoiceService invoiceService;

    public StoreController(ProductService productService, OrderService orderService, InvoiceService invoiceService) {
        this.productService = productService;
        this.orderService = orderService;
        this.invoiceService = invoiceService;
    }

    @Override
    public void addProduct(String sku, String name, BigDecimal price, int stock) {
        productService.addProduct(sku, name, price, stock);
    }

    @Override
    public int stock(String sku) {
        return productService.getStock(sku);
    }

    @Override
    public String placeOrder(String customer, List<OrderLine> lines) {
        if (lines.isEmpty()) {
            return "ERROR: puste zamowienie";
        }
        for (OrderLine line : lines) {
            if (line.quantity() <= 0) {
                return "ERROR: niepoprawna ilosc";
            }
        }
        return orderService.placeOrder(customer, lines);
    }

    @Override
    public String cancelOrder(String orderId) {
        return orderService.cancelOrder(orderId);
    }

    @Override
    public String issueInvoice(String orderId) {
        return invoiceService.issueInvoice(orderId);
    }
}
