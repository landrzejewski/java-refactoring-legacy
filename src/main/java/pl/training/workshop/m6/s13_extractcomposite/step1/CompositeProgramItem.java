package pl.training.workshop.m6.s13_extractcomposite.step1;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Krok 1: Extract Composite, część pierwsza - wspólna klasa bazowa kompozytów programu.
 *
 * <p>Ruchy: Extract Superclass, a potem Pull Up Field ({@code children}) i Pull Up Method
 * ({@code add}, {@code children()}). Przenieśliśmy tylko to, co w obu podklasach było
 * identyczne, łącznie z kontraktem: {@code add} odrzuca {@code null}, a {@code children()}
 * zwraca kopię tylko do odczytu.
 *
 * <p>Metody są {@code final}, bo kontrakt dzieci ma być jeden dla wszystkich kontenerów.
 * Zarządzanie dziećmi jest tylko tu, a nie w {@link ProgramItem}, więc to kompozyt
 * bezpieczny (porównaj scenę s11): {@code film.add(...)} się nie skompiluje.
 *
 * <p>Zostaje na następny krok: pole {@code name}, pętla sumująca i opis są nadal powielone
 * w podklasach.
 */
public abstract class CompositeProgramItem implements ProgramItem {
    private final List<ProgramItem> children = new ArrayList<>();

    public final void add(ProgramItem child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public final List<ProgramItem> children() {
        return List.copyOf(children);
    }
}
