package pl.training.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Dostęp do źródeł Javy w testach, które czytają kod (testy architektury, bramki jakości, żywa dokumentacja). */
public final class Sources {
    public static final Path MAIN = Path.of("src", "main", "java");

    private Sources() {
    }

    /** Katalog pakietu, np. {@code pl.training.workshop.m9.s03_x.step4} -> {@code src/main/java/pl/.../step4}. */
    public static Path dirOf(String packageName) {
        Path dir = MAIN.resolve(packageName.replace('.', '/'));
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("Nie ma katalogu pakietu " + packageName + ": " + dir);
        }
        return dir;
    }

    /** Wszystkie pliki {@code .java} pakietu i jego podpakietów, posortowane. */
    public static List<Path> javaFiles(String packageName) {
        try (Stream<Path> files = Files.walk(dirOf(packageName))) {
            return files.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
