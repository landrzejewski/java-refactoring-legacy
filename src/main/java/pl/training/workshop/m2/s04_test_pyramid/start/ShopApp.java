package pl.training.workshop.m2.s04_test_pyramid.start;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Map;

import pl.training.workshop.m2.s04_test_pyramid.ShopEndpoint;

/**
 * Start: cały przypadek użycia w jednej metodzie - parsowanie żądania, cena, zapis do {@code orders.csv}
 * i „wysłanie” maila (dopisanie do {@code mail.log}).
 *
 * <p>Bez zmiany kodu da się to uruchomić tylko w całości, przez {@link #handle(String)} i pliki w katalogu
 * danych. Dlatego pierwszy test jest szeroki (slajd 2.4, „Strategia testowania kodu legacy”).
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
        String[] p = request.split(";");
        if (p.length != 3 || !p[0].equals("ORDER")) {
            return "ERR bad request";
        }
        String email = p[1];
        BigDecimal sum = BigDecimal.ZERO;
        int items = 0;
        for (String part : p[2].split(",")) {
            String[] x = part.split("x");
            BigDecimal price = PRICES.get(x[0]);
            if (price == null) {
                return "ERR unknown product " + x[0];
            }
            int q = Integer.parseInt(x[1]);
            sum = sum.add(price.multiply(BigDecimal.valueOf(q)));
            items += q;
        }
        if (items >= 10) {
            sum = sum.multiply(new BigDecimal("0.95")).setScale(2, RoundingMode.HALF_UP);
        }
        if (sum.compareTo(new BigDecimal("200.00")) < 0) {
            sum = sum.add(new BigDecimal("14.99"));
        }
        try {
            Path orders = dir.resolve("orders.csv");
            if (!Files.exists(orders)) {
                Files.writeString(orders, "id;email;total\n");
            }
            String id = "ZAM-" + Files.readAllLines(orders).size();
            Files.writeString(orders, id + ";" + email + ";" + sum.toPlainString() + "\n",
                    StandardOpenOption.APPEND);
            Files.writeString(dir.resolve("mail.log"),
                    "TO " + email + ": Zamowienie " + id + " na kwote " + sum.toPlainString() + " zl\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return "OK " + id + " " + sum.toPlainString();
        } catch (IOException e) {
            return "ERR io " + e.getMessage();
        }
    }
}
