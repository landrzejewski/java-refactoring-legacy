package pl.training.workshop.m5.s09_sealed.step3;

/**
 * Płatność kartą jako rekord: niezmienna wartość, kanoniczny konstruktor {@code Card(String)} taki sam jak
 * wcześniej (punkt wejścia testów). Akcesor nazywa się teraz {@code number()}, a {@code equals}/{@code hashCode}
 * porównują wartości, a nie tożsamość.
 */
public record Card(String number) implements PaymentMethod {
}
