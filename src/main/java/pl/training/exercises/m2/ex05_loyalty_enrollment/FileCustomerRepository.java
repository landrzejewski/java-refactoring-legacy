package pl.training.exercises.m2.ex05_loyalty_enrollment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Produkcyjna baza klientów w pliku (wiersz {@code id;phone;member;points}). Fake w testach musi zachowywać się
 * tak samo - sprawdza to test kontraktowy uruchamiany na obu implementacjach. Nie zmieniaj.
 */
public class FileCustomerRepository implements CustomerRepository {
    private final Path file;

    public FileCustomerRepository(Path file) {
        this.file = file;
    }

    @Override
    public Customer find(String customerId) {
        return lines().stream()
                .map(line -> line.split(";"))
                .filter(fields -> fields[0].equals(customerId))
                .map(f -> new Customer(f[0], f[1], Boolean.parseBoolean(f[2]), Integer.parseInt(f[3])))
                .findFirst()
                .orElse(null);
    }

    @Override
    public void save(Customer customer) {
        List<String> result = new ArrayList<>();
        boolean replaced = false;
        for (String line : lines()) {
            if (line.split(";")[0].equals(customer.id())) {
                result.add(format(customer));
                replaced = true;
            } else {
                result.add(line);
            }
        }
        if (!replaced) {
            result.add(format(customer));
        }
        try {
            Files.write(file, result);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String format(Customer c) {
        return c.id() + ";" + c.phone() + ";" + c.member() + ";" + c.points();
    }

    private List<String> lines() {
        try {
            return Files.exists(file) ? Files.readAllLines(file) : List.of();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
