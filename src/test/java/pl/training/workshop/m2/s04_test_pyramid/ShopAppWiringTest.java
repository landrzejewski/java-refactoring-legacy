package pl.training.workshop.m2.s04_test_pyramid;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test systemowy okablowania: aplikacja zbudowana konstruktorem produkcyjnym, prawdziwe pliki w {@code @TempDir}.
 * Jedyny test szeroki, który zostaje po kroku 4 - chroni składanie aplikacji z części, czego nie widzi
 * żaden test jednostkowy ani integracyjny pojedynczej części (slajd 2.4, „Dobór testu do rodzaju zmiany”).
 */
@Tag("system")
abstract class ShopAppWiringTest {
    @TempDir
    Path dataDir;

    /** Hook wariantu: aplikacja z konstruktorem produkcyjnym - nie zmieniaj sygnatury w wariantach. */
    protected abstract ShopEndpoint newApp(Path dataDir);

    protected ShopEndpoint app() {
        return newApp(dataDir);
    }

    protected List<String> ordersFile() throws IOException {
        return Files.readAllLines(dataDir.resolve("orders.csv"));
    }

    protected List<String> mailLog() throws IOException {
        return Files.readAllLines(dataDir.resolve("mail.log"));
    }

    @Test
    @DisplayName("okablowanie: odpowiedź, wiersz w orders.csv i wpis w mail.log z jednego żądania")
    void productionWiringWritesOrderAndMail() throws IOException {
        assertEquals("OK ZAM-1 114.98", app().handle("ORDER;jan@example.com;A-100x2,C-300x1"));
        assertEquals(List.of("id;email;total", "ZAM-1;jan@example.com;114.98"), ordersFile());
        assertEquals(List.of("TO jan@example.com: Zamowienie ZAM-1 na kwote 114.98 zl"), mailLog());
    }
}
