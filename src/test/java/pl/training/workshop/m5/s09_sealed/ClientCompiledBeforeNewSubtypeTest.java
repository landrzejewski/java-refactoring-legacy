package pl.training.workshop.m5.s09_sealed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.tools.ToolProvider;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Demonstracja ze slajdu „Zgodność zmian hierarchii z istniejącymi klientami”: kompilator sprawdza kompletność
 * {@code switch} tylko przy kompilacji klienta. Klient skompilowany z wersją 1 biblioteki ({@code permits Card,
 * Blik}) uruchomiony z wersją 2 ({@code permits Card, Blik, PayPo}) dostaje {@code MatchException}.
 *
 * <p>Test nie zależy od wariantu sceny: kompiluje małe źródła w {@code @TempDir} przez {@code javax.tools}.
 */
@DisplayName("m5/s09 klient skompilowany przed dodaniem podtypu")
class ClientCompiledBeforeNewSubtypeTest {
    private static final String CLIENT = """
            package client;
            import lib.*;
            public class Fees {
                public static String fee(PaymentMethod method) {
                    return switch (method) {
                        case Card card -> "card";
                        case Blik blik -> "blik";
                    };
                }
            }
            """;

    @TempDir
    Path dir;

    @Test
    @DisplayName("stary klient + nowy podtyp = MatchException w czasie działania")
    void oldClientThrowsMatchExceptionForNewSubtype() throws Exception {
        Path v1 = compile("v1", List.of(
                source("lib/PaymentMethod.java", "package lib; public sealed interface PaymentMethod permits Card, Blik { }"),
                source("lib/Card.java", "package lib; public record Card() implements PaymentMethod { }"),
                source("lib/Blik.java", "package lib; public record Blik() implements PaymentMethod { }"),
                source("client/Fees.java", CLIENT)));
        Path v2 = compile("v2", List.of(
                source("lib/PaymentMethod.java", "package lib; public sealed interface PaymentMethod permits Card, Blik, PayPo { }"),
                source("lib/Card.java", "package lib; public record Card() implements PaymentMethod { }"),
                source("lib/Blik.java", "package lib; public record Blik() implements PaymentMethod { }"),
                source("lib/PayPo.java", "package lib; public record PayPo() implements PaymentMethod { }")));

        // biblioteka w wersji 2 przed starym katalogiem, więc klasy lib.* pochodzą z v2, a client.Fees z v1
        try (var loader = new URLClassLoader(new URL[] {v2.toUri().toURL(), v1.toUri().toURL()}, null)) {
            Class<?> paymentMethod = loader.loadClass("lib.PaymentMethod");
            Method fee = loader.loadClass("client.Fees").getMethod("fee", paymentMethod);
            Object card = loader.loadClass("lib.Card").getConstructor().newInstance();
            Object payPo = loader.loadClass("lib.PayPo").getConstructor().newInstance();

            assertEquals("card", fee.invoke(null, card));
            var error = assertThrows(InvocationTargetException.class, () -> fee.invoke(null, payPo));
            assertInstanceOf(MatchException.class, error.getCause());
        }
    }

    private Path source(String relative, String text) throws IOException {
        Path file = dir.resolve("src").resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
        return file;
    }

    private Path compile(String name, List<Path> sources) throws IOException {
        Path out = Files.createDirectories(dir.resolve(name));
        List<String> args = new ArrayList<>(List.of("-d", out.toString(), "--release", "25"));
        sources.forEach(source -> args.add(source.toString()));
        int status = ToolProvider.getSystemJavaCompiler().run(null, null, null, args.toArray(String[]::new));
        assertEquals(0, status, "kompilacja " + name);
        return out;
    }
}
