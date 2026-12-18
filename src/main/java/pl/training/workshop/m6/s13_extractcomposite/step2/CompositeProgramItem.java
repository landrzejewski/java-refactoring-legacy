package pl.training.workshop.m6.s13_extractcomposite.step2;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Krok 2: Extract Composite, część druga - w nadklasie wszystko, co naprawdę wspólne.
 *
 * <p>Ruchy w tym kroku:
 * <ul>
 *   <li>Pull Up Field i Pull Up Constructor Body dla {@code name} - podklasy wołają
 *       {@code super(name)};</li>
 *   <li>Extract Method i Pull Up Method dla pętli sumującej - {@code childrenMinutes()}.
 *       To tylko wspólny fragment reguły czasu, a nie cała reguła;</li>
 *   <li>Form Template Method dla {@code describe()} - szkielet opisu jest tutaj, a podklasy
 *       podają tylko {@code label()} ("Maraton", "Blok").</li>
 * </ul>
 *
 * <p>Celowo zostało w podklasach: {@code minutes()}. Pętle wyglądały podobnie, ale maraton
 * dolicza przerwy, a blok nie. Podciągnięcie całego {@code minutes()} do bazy zmieniłoby
 * czas maratonu, a parametr "czy doliczać przerwy" ukryłby dwie reguły pod jedną nazwą.
 *
 * <p>Kiedy to przesada: przy jednym kontenerze nadklasa nic nie daje. Extract Composite
 * opłaca się, gdy kontenerów jest kilka i dochodzą nowe operacje na dzieciach.
 */
public abstract class CompositeProgramItem implements ProgramItem {
    private final String name;
    private final List<ProgramItem> children = new ArrayList<>();

    protected CompositeProgramItem(String name) {
        this.name = name;
    }

    public final void add(ProgramItem child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public final List<ProgramItem> children() {
        return List.copyOf(children);
    }

    protected final int childrenMinutes() {
        int total = 0;
        for (ProgramItem child : children) {
            total += child.minutes();
        }
        return total;
    }

    // Szkielet opisu (metoda szablonowa); różnica między kontenerami to tylko label().
    @Override
    public final String describe() {
        return label() + " " + name + " (" + minutes() + " min) "
                + children.stream().map(ProgramItem::describe).toList();
    }

    protected abstract String label();
}
