package pl.training.workshop.m6.s13_extractcomposite.start;

/**
 * Start: komponent - element programu kina: pojedynczy film albo kontener filmów.
 *
 * <p>Role: {@link Film} to liść, {@link Marathon} i {@link ShortsBlock} to kompozyty. Każdy
 * kompozyt realizuje jednak wzorzec na własną rękę, z własną kopią obsługi dzieci.
 */
public interface ProgramItem {
    int minutes();

    String describe();
}
