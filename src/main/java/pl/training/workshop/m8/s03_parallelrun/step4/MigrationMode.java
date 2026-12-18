package pl.training.workshop.m8.s03_parallelrun.step4;

/**
 * Krok 4: jawny tryb migracji zamiast flagi boolean - trzy tryby ze slajdu 8.1:
 * {@code LEGACY} (tylko stara, natychmiastowy powrót), {@code SHADOW} (stara autorytatywna,
 * nowa w cieniu) i {@code CANDIDATE} (tylko nowa). Flaga boolean nie zmieściłaby trzech stanów.
 */
public enum MigrationMode {
    LEGACY,
    SHADOW,
    CANDIDATE
}
