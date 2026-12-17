package pl.training.exercises.m7.ex03_clinic.solution;

import java.time.LocalDateTime;

import pl.training.exercises.m7.ex03_clinic.Doctor;
import pl.training.exercises.m7.ex03_clinic.Patient;

public record Visit(String id, Patient patient, Doctor doctor, LocalDateTime start) {
}
