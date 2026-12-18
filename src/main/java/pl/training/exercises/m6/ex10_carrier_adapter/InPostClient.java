package pl.training.exercises.m6.ex10_carrier_adapter;

/**
 * API kuriera nr 1 (kod dostawcy - nie zmieniaj). Waga w GRAMACH, kod pocztowy z myślnikiem ({@code 00-950}).
 * Błąd zgłasza kodem w odpowiedzi: 0 oznacza sukces, inne wartości - odrzucenie przesyłki.
 */
public interface InPostClient {
    InPostResponse createShipment(String reference, int weightGrams, String postCode);
}
