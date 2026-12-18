package pl.training.workshop.m2.s04_test_pyramid.step4;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import pl.training.workshop.m2.s04_test_pyramid.OrderRepository;
import pl.training.workshop.m2.s04_test_pyramid.PlacedOrder;

/**
 * Zapis zamówień w {@code orders.csv} wyodrębniony z {@code ShopApp} (Extract Class).
 *
 * <p>Format pliku (nagłówek {@code id;email;total}, kolumny w tej kolejności, kropka dziesiętna) czyta
 * system księgowy, więc to odwzorowanie danych na zewnątrz. Sprawdza je test integracyjny z prawdziwym
 * plikiem - test z repozytorium w pamięci go nie widzi (slajd 2.4, „Dobór testu do rodzaju zmiany”).
 */
public class CsvOrderRepository implements OrderRepository {
    private static final String HEADER = "id;email;total";

    private final Path file;

    public CsvOrderRepository(Path file) {
        this.file = file;
    }

    @Override
    public void save(PlacedOrder order) {
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, HEADER + "\n");
            }
            Files.writeString(file, order.id() + ";" + order.email() + ";" + order.total().toPlainString() + "\n",
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public List<PlacedOrder> findAll() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return Files.readAllLines(file).stream()
                    .skip(1)
                    .map(line -> line.split(";"))
                    .map(f -> new PlacedOrder(f[0], f[1], new BigDecimal(f[2])))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
