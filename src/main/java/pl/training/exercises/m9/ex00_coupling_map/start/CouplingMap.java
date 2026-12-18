package pl.training.exercises.m9.ex00_coupling_map.start;

import java.util.List;
import java.util.Map;
import java.util.Set;

import pl.training.exercises.m9.ex00_coupling_map.Coupling;
import pl.training.exercises.m9.ex00_coupling_map.CouplingDocumentation;

/**
 * Mapa sprzężeń modułów wysyłki i powiadomień - do uzupełnienia (README ćwiczenia).
 * Dopóki {@link #couplings()} jest puste, testy dokumentacji są pomijane. Pierwszy wpis je włącza:
 * od tej chwili mapa musi być kompletna i zgodna z kodem.
 */
public final class CouplingMap implements CouplingDocumentation {

    @Override
    public List<Coupling> couplings() {
        return List.of();
    }

    @Override
    public Map<String, String> tableOwners() {
        return Map.of();
    }

    @Override
    public Set<String> tableAccess() {
        return Set.of();
    }
}
