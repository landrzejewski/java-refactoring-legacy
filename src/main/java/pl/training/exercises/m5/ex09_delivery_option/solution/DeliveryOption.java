package pl.training.exercises.m5.ex09_delivery_option.solution;

/**
 * Rozwiązanie: hierarchia zamknięta. Nowy sposób dostawy wymaga dopisania go do {@code permits}, a kompilator
 * wskaże każdy {@code switch}, który trzeba uzupełnić.
 */
public sealed interface DeliveryOption permits Courier, Locker, Pickup {
}
