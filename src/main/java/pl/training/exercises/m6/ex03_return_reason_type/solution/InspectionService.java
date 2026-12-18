package pl.training.exercises.m6.ex03_return_reason_type.solution;

/** Oględziny zwróconego towaru w magazynie. */
public class InspectionService {
    public void markDamaged(ReturnItem item) {
        item.setReason(ReturnReason.DAMAGED);
    }
}
