package pl.training.exercises.m9.ex01_store_modules.start.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import pl.training.exercises.m9.ex01_store_modules.start.model.Invoice;
import pl.training.exercises.m9.ex01_store_modules.start.model.Order;
import pl.training.exercises.m9.ex01_store_modules.start.model.OrderItem;
import pl.training.exercises.m9.ex01_store_modules.start.model.Product;
import pl.training.exercises.m9.ex01_store_modules.start.repository.InvoiceRepository;
import pl.training.exercises.m9.ex01_store_modules.start.repository.OrderRepository;
import pl.training.exercises.m9.ex01_store_modules.start.repository.ProductRepository;

public class InvoiceService {

    private static final BigDecimal VAT_FACTOR = new BigDecimal("1.23");

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public InvoiceService(InvoiceRepository invoiceRepository, OrderRepository orderRepository,
                          ProductRepository productRepository) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    public String issueInvoice(String orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            return "ERROR: nieznane zamowienie " + orderId;
        }
        if (order.getStatus().equals("CANCELLED")) {
            return "ERROR: zamowienie anulowane";
        }
        Invoice existing = invoiceRepository.findByOrderId(orderId);
        if (existing != null) {
            return existing.getContent();
        }
        String number = invoiceRepository.nextNumber();
        StringBuilder text = new StringBuilder();
        text.append("FAKTURA ").append(number).append(" do zamowienia ").append(orderId).append("\n");
        text.append("Klient: ").append(order.getCustomer()).append("\n");
        BigDecimal gross = BigDecimal.ZERO;
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findBySku(item.getSku());
            BigDecimal value = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            text.append(product.getName()).append(" x").append(item.getQuantity())
                    .append(" po ").append(item.getUnitPrice().setScale(2, RoundingMode.HALF_UP))
                    .append(" = ").append(value.setScale(2, RoundingMode.HALF_UP)).append("\n");
            gross = gross.add(value);
        }
        gross = gross.add(order.getShipping()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = gross.divide(VAT_FACTOR, 2, RoundingMode.HALF_UP);
        text.append("Dostawa: ").append(order.getShipping()).append("\n");
        text.append("Brutto: ").append(gross).append(", netto: ").append(net)
                .append(", VAT: ").append(gross.subtract(net)).append("\n");
        invoiceRepository.save(new Invoice(number, orderId, text.toString()));
        return text.toString();
    }
}
