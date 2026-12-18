package pl.training.support;

import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Test wyniku wzorcowego (golden master, approval testing).
 *
 * <p>Wynik działania programu porównujemy z zatwierdzonym plikiem
 * {@code src/test/resources/approved/<nazwa>}. Przy różnicy test zapisuje obok plik
 * {@code <nazwa>.received} i pokazuje pierwsze różniące się linie. Zatwierdzenie zmiany to
 * świadome skopiowanie {@code .received} na plik wzorcowy - po przeczytaniu różnic, nigdy w ciemno.
 *
 * <p>Gdy pliku wzorcowego jeszcze nie ma, test kończy się błędem i zostawia {@code .received}:
 * pierwszy wynik też trzeba przeczytać przed zatwierdzeniem.
 */
public final class Approvals {
    private static final Path APPROVED = Path.of("src", "test", "resources", "approved");
    private static final int SHOWN_DIFFERENCES = 5;

    private Approvals() {
    }

    public static void verify(String name, String actual) {
        String normalized = normalize(actual);
        Path approvedFile = APPROVED.resolve(name);
        Path receivedFile = APPROVED.resolve(name + ".received");
        if (!Files.exists(approvedFile)) {
            write(receivedFile, normalized);
            fail("Brak zatwierdzonego wyniku " + approvedFile + ". Przeczytaj " + receivedFile
                    + " i jeśli wynik jest właściwy, zmień jego nazwę na " + approvedFile.getFileName());
        }
        String approved = normalize(read(approvedFile));
        if (approved.equals(normalized)) {
            deleteIfExists(receivedFile);
            return;
        }
        write(receivedFile, normalized);
        fail("Wynik różni się od zatwierdzonego " + approvedFile + " (otrzymany: " + receivedFile + ")\n"
                + differences(approved, normalized));
    }

    /** Pierwsze różniące się linie w czytelnej postaci. */
    static String differences(String expected, String actual) {
        List<String> left = expected.lines().toList();
        List<String> right = actual.lines().toList();
        var out = new StringBuilder();
        int shown = 0;
        for (int i = 0; i < Math.max(left.size(), right.size()) && shown < SHOWN_DIFFERENCES; i++) {
            String a = i < left.size() ? left.get(i) : "<brak linii>";
            String b = i < right.size() ? right.get(i) : "<brak linii>";
            if (!a.equals(b)) {
                out.append("linia ").append(i + 1).append(":\n")
                        .append("  zatwierdzone: ").append(a).append('\n')
                        .append("  otrzymane:    ").append(b).append('\n');
                shown++;
            }
        }
        return out.toString();
    }

    private static String normalize(String text) {
        String unix = text.replace("\r\n", "\n");
        return unix.endsWith("\n") ? unix : unix + "\n";
    }

    private static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(Path file, String text) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void deleteIfExists(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
