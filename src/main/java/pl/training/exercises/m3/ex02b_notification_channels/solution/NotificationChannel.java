package pl.training.exercises.m3.ex02b_notification_channels.solution;

/**
 * Kanał powiadomień: cała wiedza o kanale w jednej klasie. Zamknięte na nowe kanały, ale nowa operacja
 * (np. godziny ciszy nocnej) zmieni ten interfejs i każdą implementację - to świadomy wybór osi zmian.
 */
interface NotificationChannel {
    int maxLength();

    String format(String message);
}
