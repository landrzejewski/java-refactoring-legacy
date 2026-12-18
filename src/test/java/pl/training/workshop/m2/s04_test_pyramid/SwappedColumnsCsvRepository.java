package pl.training.workshop.m2.s04_test_pyramid;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Błędna wersja repozytorium CSV: zapisuje kolumny {@code id;total;email} pod nagłówkiem {@code id;email;total}
 * i czyta je z tą samą zamianą. Taki błąd powstaje np. przy „porządkowaniu” kolejności pól rekordu.
 */
final class SwappedColumnsCsvRepository implements OrderRepository {
    private final Path file;

    SwappedColumnsCsvRepository(Path file) {
        this.file = file;
    }

    @Override
    public void save(PlacedOrder order) {
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, "id;email;total\n");
            }
            Files.writeString(file, order.id() + ";" + order.total().toPlainString() + ";" + order.email() + "\n",
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public List<PlacedOrder> findAll() {
        try {
            return Files.readAllLines(file).stream().skip(1).map(line -> line.split(";"))
                    .map(f -> new PlacedOrder(f[0], f[2], new BigDecimal(f[1]))).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
