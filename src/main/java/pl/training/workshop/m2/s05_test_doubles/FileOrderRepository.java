package pl.training.workshop.m2.s05_test_doubles;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Produkcyjne repozytorium zamówień w pliku (wiersz {@code id;email;total}). Wspólne dla wszystkich wariantów
 * sceny. Ten sam test kontraktowy ({@code OrderRepositoryContract}) działa na nim i na fake'u w pamięci -
 * dopiero to daje pewność, że fake zachowuje się jak prawdziwy komponent (slajd 2.5). Nie zmieniaj.
 */
public class FileOrderRepository implements OrderRepository {
    private final Path file;

    public FileOrderRepository(Path file) {
        this.file = file;
    }

    @Override
    public OrderId nextId() {
        return new OrderId("ZAM-" + (lines().size() + 1));
    }

    @Override
    public void save(Order order) {
        if (find(order.id()) != null) {
            throw new DuplicateOrderException(order.id());
        }
        try {
            Files.writeString(file, order.id().value() + ";" + order.email() + ";" + order.total().toPlainString() + "\n",
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public Order find(OrderId id) {
        return lines().stream()
                .map(line -> line.split(";"))
                .filter(fields -> fields[0].equals(id.value()))
                .map(fields -> new Order(new OrderId(fields[0]), fields[1], new BigDecimal(fields[2])))
                .findFirst()
                .orElse(null);
    }

    private List<String> lines() {
        try {
            return Files.exists(file) ? Files.readAllLines(file) : List.of();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
