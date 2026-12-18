package pl.training.workshop.m8.s08_qualitygate;

import java.nio.file.Path;

/**
 * Stabilny kontrakt sceny: co bramka ma sprawdzić. Wspólny dla start i wszystkich kroków, dzięki
 * czemu ta sama próbka ({@code sample/clean}, {@code sample/dirty}) trafia do każdej wersji bramki.
 * Próbki są danymi testowymi: testy sprawdzają w nich numery linii, więc ich nie edytujemy.
 *
 * @param sources    katalog ze źródłami domeny (bez podkatalogów)
 * @param testSource plik testu kluczowej klasy
 * @param keyClass   prosta nazwa kluczowej klasy domeny, np. PriceTable
 * @param testClass  pełna nazwa klasy testowej do uruchomienia
 */
public record GateInput(Path sources, Path testSource, String keyClass, String testClass) {
}
