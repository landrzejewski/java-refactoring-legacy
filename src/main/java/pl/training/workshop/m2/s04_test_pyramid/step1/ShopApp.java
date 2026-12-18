package pl.training.workshop.m2.s04_test_pyramid.step1;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m2.s04_test_pyramid.OrderLine;
import pl.training.workshop.m2.s04_test_pyramid.ShopEndpoint;

/**
 * Krok 1: Extract Method pod osłoną testu systemowego - {@code price}, {@code save}, {@code notifyCustomer}.
 *
 * <p>Pierwszy ruch, na jaki pozwala szeroki test: bez nowych klas, tylko nazwane fragmenty. Kolejność
 * sprawdzeń przy parsowaniu zostaje ta sama: najpierw indeks towaru, potem liczba sztuk.
 */
public class ShopApp implements ShopEndpoint {
    private static final Map<String, BigDecimal> PRICES = Map.of(
            "A-100", new BigDecimal("45.00"),
            "B-200", new BigDecimal("120.00"),
            "C-300", new BigDecimal("9.99"),
            "D-400", new BigDecimal("5.00"));

    private final Path dir;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Katalog danych z konfiguracji serwera. */
    public ShopApp(Path dataDir) {
        this.dir = dataDir;
    }

    @Override
    public String handle(String request) {
        String[] fields = request.split(";");
        if (fields.length != 3 || !fields[0].equals("ORDER")) {
            return "ERR bad request";
        }
        String email = fields[1];
        List<OrderLine> lines = new ArrayList<>();
        for (String part : fields[2].split(",")) {
            String[] skuAndQuantity = part.split("x");
            if (!PRICES.containsKey(skuAndQuantity[0])) {
                return "ERR unknown product " + skuAndQuantity[0];
            }
            lines.add(new OrderLine(skuAndQuantity[0], Integer.parseInt(skuAndQuantity[1])));
        }
        BigDecimal total = price(lines);
        try {
            String id = save(email, total);
            notifyCustomer(email, id, total);
            return "OK " + id + " " + total.toPlainString();
        } catch (IOException e) {
            return "ERR io " + e.getMessage();
        }
    }

    private BigDecimal price(List<OrderLine> lines) {
        BigDecimal sum = BigDecimal.ZERO;
        int items = 0;
        for (OrderLine line : lines) {
            sum = sum.add(PRICES.get(line.sku()).multiply(BigDecimal.valueOf(line.quantity())));
            items += line.quantity();
        }
        if (items >= 10) {
            sum = sum.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
        }
        if (sum.compareTo(new BigDecimal("200.00")) < 0) {
            sum = sum.add(new BigDecimal("14.99"));
        }
        return sum;
    }

    private String save(String email, BigDecimal total) throws IOException {
        Path orders = dir.resolve("orders.csv");
        if (!Files.exists(orders)) {
            Files.writeString(orders, "id;email;total\n");
        }
        String id = "ZAM-" + Files.readAllLines(orders).size();
        Files.writeString(orders, id + ";" + email + ";" + total.toPlainString() + "\n", StandardOpenOption.APPEND);
        return id;
    }

    private void notifyCustomer(String email, String id, BigDecimal total) throws IOException {
        Files.writeString(dir.resolve("mail.log"),
                "TO " + email + ": Zamowienie " + id + " na kwote " + total.toPlainString() + " zl\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
