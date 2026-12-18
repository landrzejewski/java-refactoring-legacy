package pl.training.workshop.m9.s01_packagebymodule.step3.repertoire;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.shared.Money;

/** Krok 3: wnętrze repertuaru, widoczne tylko w pakiecie. */
final class ScreeningRepository {
    private final Map<String, Screening> rows = new LinkedHashMap<>();

    ScreeningRepository() {
        save(new Screening("S1", "Diuna", Money.of("40.00"), 12));
        save(new Screening("S2", "Amator", Money.of("25.00"), 3));
    }

    Screening find(String id) {
        return rows.get(id);
    }

    Collection<Screening> all() {
        return rows.values();
    }

    void save(Screening screening) {
        rows.put(screening.id(), screening);
    }
}
