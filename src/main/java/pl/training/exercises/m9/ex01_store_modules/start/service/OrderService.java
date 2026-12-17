package pl.training.exercises.m9.ex01_store_modules.start.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m9.ex01_store_modules.OrderLine;
import pl.training.exercises.m9.ex01_store_modules.start.model.Order;
import pl.training.exercises.m9.ex01_store_modules.start.model.OrderItem;
import pl.training.exercises.m9.ex01_store_modules.start.model.Product;
import pl.training.exercises.m9.ex01_store_modules.start.repository.InvoiceRepository;
import pl.training.exercises.m9.ex01_store_modules.start.repository.OrderRepository;
import pl.training.exercises.m9.ex01_store_modules.start.repository.ProductRepository;

public class OrderService {

    private static final BigDecimal FREE_SHIPPING_FROM = new BigDecimal("100.00");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("12.00");

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        InvoiceRepository invoiceRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public String placeOrder(String customer, List<OrderLine> lines) {
        Map<String, Integer> quantities = new LinkedHashMap<>();
        for (OrderLine line : lines) {
            quantities.merge(line.sku(), line.quantity(), Integer::sum);
        }
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            Product product = productRepository.findBySku(entry.getKey());
            if (product == null) {
                return "ERROR: nieznany produkt " + entry.getKey();
            }
            if (product.getStock() < entry.getValue()) {
                return "ERROR: brak towaru " + entry.getKey() + " (dostepne " + product.getStock() + ")";
            }
        }
        Order order = new Order(orderRepository.nextId(), customer);
        BigDecimal goods = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            Product product = productRepository.findBySku(entry.getKey());
            product.setStock(product.getStock() - entry.getValue());
            order.getItems().add(new OrderItem(product.getSku(), entry.getValue(), product.getPrice()));
            goods = goods.add(product.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
        }
        order.setShipping(goods.compareTo(FREE_SHIPPING_FROM) < 0 ? SHIPPING_FEE : BigDecimal.ZERO.setScale(2));
        order.setStatus("NEW");
        orderRepository.save(order);
        return order.getId();
    }

    public String cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (order.getStatus().equals("CANCELLED")) {
            return "ERROR: zamowienie juz anulowane";
        }
        if (invoiceRepository.findByOrderId(orderId) != null) {
            return "ERROR: zamowienie zafakturowane";
        }
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findBySku(item.getSku());
            product.setStock(product.getStock() + item.getQuantity());
        }
        order.setStatus("CANCELLED");
        return "ANULOWANO " + orderId;
    }
}
