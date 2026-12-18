package pl.training.workshop.m6.s03_type_code_class.step3;

import java.util.List;

/** Eksport dla księgowości. Księgowość importuje kolumnę {@code status} jako liczbę 1, 2 albo 3. */
public class OrderCsvExport {
    public String export(List<Order> orders) {
        StringBuilder csv = new StringBuilder("id;status;label\n");
        for (Order order : orders) {
            csv.append(order.getId()).append(';')
                    .append(order.status().code()).append(';')
                    .append(Order.label(order.status().code())).append('\n');
        }
        return csv.toString();
    }
}
