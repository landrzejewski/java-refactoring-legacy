package pl.training.workshop.m3.s10_isp.step1;

import java.time.LocalTime;
import java.util.List;

/**
 * Rola z perspektywy tablicy seansów: planowanie, odwoływanie i lista seansów.
 * <p>Powstała w kroku 1 przez Extract Interface z {@code CinemaAdminService}. Zmiana tej roli nie
 * dotyka już kasy ani raportu.
 */
public interface ScreeningSchedule {
    void scheduleScreening(String title, LocalTime start);

    void cancelScreening(String title);

    List<String> screenings();
}
