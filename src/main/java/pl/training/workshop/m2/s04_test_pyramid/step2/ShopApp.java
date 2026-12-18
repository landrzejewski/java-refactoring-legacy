package pl.training.workshop.m2.s04_test_pyramid.step2;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s04_test_pyramid.OrderLine;
import pl.training.workshop.m2.s04_test_pyramid.ShopEndpoint;

/**
 * Krok 2: Extract Class {@link PriceCalculator} - reguła ceny opuszcza klasę, która pisze do plików.
 *
 * <p>Test systemowy chronił ten ruch. Od teraz granice reguły (9/10 sztuk, 199.98/200.00 zł) mają testy
 * jednostkowe, które wykonują się w milisekundach i wskazują dokładnie regułę, która pękła.
 */
public class ShopApp implements ShopEndpoint {
    private final PriceCalculator prices = new PriceCalculator();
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
            if (!prices.knows(skuAndQuantity[0])) {
                return "ERR unknown product " + skuAndQuantity[0];
            }
            lines.add(new OrderLine(skuAndQuantity[0], Integer.parseInt(skuAndQuantity[1])));
        }
        BigDecimal total = prices.total(lines);
        try {
            String id = save(email, total);
            notifyCustomer(email, id, total);
            return "OK " + id + " " + total.toPlainString();
        } catch (IOException e) {
            return "ERR io " + e.getMessage();
        }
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
