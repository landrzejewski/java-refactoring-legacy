package pl.training.workshop.m2.s04_test_pyramid.step4;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import pl.training.workshop.m2.s04_test_pyramid.OrderLine;
import pl.training.workshop.m2.s04_test_pyramid.OrderRepository;
import pl.training.workshop.m2.s04_test_pyramid.PlacedOrder;
import pl.training.workshop.m2.s04_test_pyramid.PriceRules;
import pl.training.workshop.m2.s04_test_pyramid.ShopEndpoint;

/**
 * Krok 4: Parameterize Constructor - {@code ShopApp} dostaje części z zewnątrz, a konstruktor z katalogiem
 * danych tylko je składa (okablowanie).
 *
 * <p>Zmiana w kodzie jest mała. Najważniejsza zmiana dotyczy testów: scenariusze systemowe przez pliki
 * zastępują szybkie testy komponentu (parsowanie, odpowiedzi), a test systemowy zostaje jeden - sprawdza
 * to, czego węższe testy nie widzą: że konstruktor produkcyjny składa właściwe części we właściwe pliki.
 */
public class ShopApp implements ShopEndpoint {
    private final PriceRules prices;
    private final OrderRepository orders;
    private final Path mailLog;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. Katalog danych z konfiguracji serwera. */
    public ShopApp(Path dataDir) {
        this(new PriceCalculator(), new CsvOrderRepository(dataDir.resolve("orders.csv")),
                dataDir.resolve("mail.log"));
    }

    /** Części podane z zewnątrz: testy komponentu podają repozytorium w pamięci. */
    public ShopApp(PriceRules prices, OrderRepository orders, Path mailLog) {
        this.prices = prices;
        this.orders = orders;
        this.mailLog = mailLog;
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
            String id = "ZAM-" + (orders.findAll().size() + 1);
            orders.save(new PlacedOrder(id, email, total));
            notifyCustomer(email, id, total);
            return "OK " + id + " " + total.toPlainString();
        } catch (UncheckedIOException e) {
            return "ERR io " + e.getCause().getMessage();
        } catch (IOException e) {
            return "ERR io " + e.getMessage();
        }
    }

    private void notifyCustomer(String email, String id, BigDecimal total) throws IOException {
        Files.writeString(mailLog,
                "TO " + email + ": Zamowienie " + id + " na kwote " + total.toPlainString() + " zl\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
