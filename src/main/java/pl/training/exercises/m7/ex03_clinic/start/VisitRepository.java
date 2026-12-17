package pl.training.exercises.m7.ex03_clinic.start;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VisitRepository {

    private final Map<String, Visit> visits = new LinkedHashMap<>();

    public void save(Visit visit) {
        visits.put(visit.id(), visit);
    }

    public Optional<Visit> findById(String id) {
        return Optional.ofNullable(visits.get(id));
    }

    public List<Visit> findAll() {
        return List.copyOf(visits.values());
    }

    public boolean existsAt(String doctorId, LocalDateTime start) {
        for (Visit visit : visits.values()) {
            if (visit.doctor().id().equals(doctorId) && visit.start().equals(start)) {
                return true;
            }
        }
        return false;
    }
}
