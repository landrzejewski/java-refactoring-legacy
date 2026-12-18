package pl.training.workshop.m3.s02d_isp;

import java.time.LocalDate;
import java.util.List;

/** Wezwania do zapłaty dla faktur po terminie (windykacja). Kontrakt sceny - nie zmieniaj. */
public interface Reminders {
    List<String> reminders(LocalDate today);
}
