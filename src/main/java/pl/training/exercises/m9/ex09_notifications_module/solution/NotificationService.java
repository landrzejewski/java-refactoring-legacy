package pl.training.exercises.m9.ex09_notifications_module.solution;

import java.util.List;

import pl.training.exercises.m9.ex09_notifications_module.solution.notifications.NotificationCenter;

/**
 * Dawna publiczna klasa powiadomień, zostawiona jako fasada dla infolinii (etap 1: pakiety).
 * Element przejściowy - właściciel: zespół powiadomień; usunąć, gdy infolinia przejdzie na {@link NotificationCenter}.
 *
 * @deprecated używaj {@link NotificationCenter#history(String)}
 */
@Deprecated
public class NotificationService {
    private final NotificationCenter center;

    public NotificationService(NotificationCenter center) {
        this.center = center;
    }

    public List<String> history(String customerId) {
        return center.history(customerId);
    }
}
