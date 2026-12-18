package pl.training.workshop.m8.s11_livingdocs.step1;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Krok 1: dokument żywy generowany z kodu.
 * <p>
 * Co się zmieniło: {@link #render(List)} buduje tabelę Markdown z {@code Routing.routes()},
 * {@link #location()} wylicza ścieżkę {@code ROUTING.md} obok kodu, a {@link #main(String[])}
 * zapisuje tam dokument. Wygenerowany plik zastępuje dokument pisany ręcznie. Co bez zmian: routing.
 * <p>
 * Sam generator nie wystarczy - ktoś zawsze zapomni go uruchomić. Dlatego test porównuje zapisany
 * {@code ROUTING.md} z wynikiem {@code render} i zatrzymuje build, gdy się różnią.
 */
public final class RoutingDoc {
    private RoutingDoc() {
    }

    public static String render(List<Routing.Route> routes) {
        StringBuilder md = new StringBuilder("# Routing CineLegacy\n\n")
                .append("Plik generowany z Routing.routes() przez RoutingDoc - nie edytuj ręcznie.\n\n")
                .append("| Operacja | Obsługuje |\n")
                .append("| --- | --- |\n");
        for (Routing.Route route : routes) {
            md.append("| " + route.operation() + " | " + route.target() + " |").append('\n');
        }
        return md.toString();
    }

    /** Ścieżka dokumentu obok kodu - liczona z pakietu, więc działa też po "jump" do start. */
    public static Path location() {
        return Path.of("src/main/java", RoutingDoc.class.getPackageName().replace('.', '/'), "ROUTING.md");
    }

    /** Regeneracja dokumentu - uruchom z katalogu głównego repozytorium. */
    public static void main(String[] args) throws IOException {
        Files.writeString(location(), render(Routing.routes()));
    }
}
