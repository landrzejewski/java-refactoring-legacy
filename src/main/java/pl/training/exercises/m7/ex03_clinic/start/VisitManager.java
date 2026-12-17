package pl.training.exercises.m7.ex03_clinic.start;

import java.time.LocalDateTime;
import java.util.List;

public class VisitManager {

    private final VisitRepository repository;

    public VisitManager(VisitRepository repository) {
        this.repository = repository;
    }

    public void save(Visit visit) {
        repository.save(visit);
    }

    public boolean isTaken(String doctorId, LocalDateTime start) {
        return repository.existsAt(doctorId, start);
    }

    public List<Visit> all() {
        return repository.findAll();
    }

    public Visit get(String visitId) {
        return repository.findById(visitId)
                .orElseThrow(() -> new IllegalArgumentException("Nieznana wizyta: " + visitId));
    }
}
