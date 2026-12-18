package pl.training.workshop.m6.s16_extract_composite.step4;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import pl.training.workshop.m6.s16_extract_composite.Block;

/**
 * Krok 4: pole prywatne, a getter zwraca kopię - jedna reguła dla wszystkich bloków złożonych.
 *
 * <p>Dla sekcji to ŚWIADOMA zmiana zachowania (żywa lista -> kopia), a nie refaktoryzacja: osobny commit
 * i osobny test ({@code sectionChildrenIsCopy}). Bezpieczna dopiero po kroku 1, w którym jedyny klient
 * piszący przez getter ({@code PageEditor}) przeszedł na {@code add}.
 *
 * <p>{@code text()} zostaje w podklasach: sekcja łączy teksty nowymi liniami, lista dodaje „- ”. Pętle
 * wyglądają podobnie, ale to dwie reguły (slajd „Podobieństwo kodu a wspólna reguła”).
 */
public abstract class CompositeBlock implements Block {
    private final List<Block> children = new ArrayList<>();

    public void add(Block child) {
        children.add(Objects.requireNonNull(child, "child"));
    }

    public List<Block> children() {
        return List.copyOf(children);
    }
}
