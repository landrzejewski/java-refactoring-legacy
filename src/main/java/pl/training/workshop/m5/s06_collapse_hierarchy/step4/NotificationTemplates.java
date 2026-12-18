package pl.training.workshop.m5.s06_collapse_hierarchy.step4;

import java.util.Properties;

/**
 * Szablony treści z pliku {@code notification-templates.properties}. Klucze w pliku zostają bez zmian
 * ({@code EmailNotification=...}), ale wyznacza je kanał, a nie klasa obiektu (krok 3).
 */
class NotificationTemplates {
    private final Properties templates;

    NotificationTemplates(Properties templates) {
        this.templates = templates;
    }

    String render(Notification notification) {
        String key = NotificationTypes.nameOf(notification.channel());
        String template = templates.getProperty(key);
        if (template == null) {
            throw new IllegalStateException("no template for " + key);
        }
        return template.formatted(notification.body());
    }
}
