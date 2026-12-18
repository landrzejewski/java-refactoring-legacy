package pl.training.exercises.m3.ex04_returns_use_case;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Ratchet;
import pl.training.support.SourceDependencies;
import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex04. Wspólny dla start (Twój kod) i solution. */
abstract class ReturnsContractTest {
    private static final Pattern TECHNICAL_TYPE = Pattern.compile("\\b(Jdbc|CourierHttp)\\b");

    private final EventLog log = new EventLog();
    private final Jdbc jdbc = (sql, params) -> {
        log.record("SQL " + sql + " " + Arrays.toString(params));
        return 7;
    };
    private final CourierHttp courier = (path, form) -> {
        log.record("POST " + path + " " + form);
        return "PK-1";
    };

    protected abstract ReturnsEndpoint compose(Jdbc jdbc, CourierHttp courier);

    protected abstract String variantPackage();

    private static Map<String, String> params(String opened) {
        return Map.of("order", "Z9", "price", "49.95", "quantity", "2", "opened", opened, "address", "Rynek 1");
    }

    @Test
    @DisplayName("nieotwarty towar: pełny zwrot")
    void unopened() {
        assertEquals("202 R7 refund 99.90 pickup PK-1", compose(jdbc, courier).doPost(params("false")));
    }

    @Test
    @DisplayName("otwarte opakowanie: 10% potrącenia, zaokrąglenie HALF_UP")
    void opened() {
        assertEquals("202 R7 refund 89.91 pickup PK-1", compose(jdbc, courier).doPost(params("true")));
    }

    /** Kolejność: najpierw zapis (numer zwrotu), potem kurier z tym numerem w referencji. */
    @Test
    @DisplayName("najpierw zapis zwrotu, potem zlecenie odbioru z numerem zwrotu")
    void savesThenSchedulesPickup() {
        compose(jdbc, courier).doPost(params("false"));
        assertEquals(List.of(
                "SQL INSERT INTO returns (order_id, refund) VALUES (?, ?) [Z9, 99.90]",
                "POST /pickups address=Rynek 1&ref=R7"), log.events());
    }

    /** Zapadka z pustym stanem bazowym: każdy import adaptera albo techniki w core zatrzymuje build. */
    @Test
    @DisplayName("reguła zależności: core nie zależy od adapterów ani od techniki")
    void dependencyRule() {
        Set<String> violations = new TreeSet<>(SourceDependencies.ofPackage(variantPackage())
                .violations(Map.of("adapter", Set.of("core"), "core", Set.of())));
        if (Files.isDirectory(Sources.dirOf(variantPackage()).resolve("core"))) {
            for (var file : Sources.javaFiles(variantPackage() + ".core")) {
                var matcher = TECHNICAL_TYPE.matcher(Sources.read(file));
                while (matcher.find()) {
                    violations.add("core uses " + matcher.group(1));
                }
            }
        }
        Ratchet.check(violations, Set.of());
    }
}
