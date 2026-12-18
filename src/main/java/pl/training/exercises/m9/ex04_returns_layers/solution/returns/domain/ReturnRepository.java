package pl.training.exercises.m9.ex04_returns_layers.solution.returns.domain;

/** Repozytorium zwrotów: interfejs należy do dziedziny, implementacja do infrastruktury. */
public interface ReturnRepository {
    String nextId();

    void save(ReturnRequest request);
}
