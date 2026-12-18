package pl.training.workshop.m6.s04_builder;

/**
 * Kontrakt sceny: dokumenty XML dla kuriera. Testy rozmawiają przez niego z każdym wariantem
 * (start, step1...). Nie zmieniaj go.
 */
public interface ManifestExport {
    /** Manifest dziennego nadania: nadawca i wszystkie paczki. */
    String dispatchManifest(Manifest manifest);

    /** Manifest zwrotów odbieranych od klientów. */
    String returnManifest(Manifest manifest);

    /** Etykieta jednej paczki z manifestu. */
    String parcelLabel(Manifest manifest, Parcel parcel);
}
