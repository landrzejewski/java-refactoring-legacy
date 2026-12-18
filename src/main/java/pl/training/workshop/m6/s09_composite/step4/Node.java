package pl.training.workshop.m6.s09_composite.step4;

/**
 * Komponent (Component) - wspólny interfejs węzłów dokumentu (slajd 6.9).
 *
 * <p>Krok 4: operacje działają na drzewie. {@link #write} dopisuje fragment węzła do jednego wspólnego
 * bufora, więc napis powstaje raz, na końcu. {@link #count} to przykład nowej operacji na strukturze:
 * wcześniej wymagałaby ponownej analizy napisu.
 *
 * <p>Interfejs jest zapieczętowany: klient wywołuje operację na korzeniu i nie musi rozróżniać rodzajów
 * węzłów. Rzutowanie {@code Node} na {@code Element} w kodzie klienta przywróciłoby ten problem.
 */
sealed interface Node permits Element, EmptyElement {
    void write(StringBuilder out);

    /** Liczba elementów o podanej nazwie w poddrzewie, łącznie z tym węzłem. */
    int count(String elementName);
}
