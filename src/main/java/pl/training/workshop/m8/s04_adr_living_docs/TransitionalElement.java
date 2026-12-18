package pl.training.workshop.m8.s04_adr_living_docs;

/**
 * Element przejściowy migracji (przełącznik, trasa, podwójny zapis, stary format) z właścicielem i warunkiem
 * usunięcia (slajd 8.4, „Dokumentacja żywa”). {@code name} wskazuje miejsce w kodzie wariantu:
 * {@code modul.Klasa#element} albo {@code Klasa#element} dla klas w korzeniu wariantu.
 */
public record TransitionalElement(String name, String owner, String removeWhen) {
}
