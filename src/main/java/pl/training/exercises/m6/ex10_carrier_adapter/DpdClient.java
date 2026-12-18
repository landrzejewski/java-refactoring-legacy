package pl.training.exercises.m6.ex10_carrier_adapter;

/**
 * API kuriera nr 2 (kod dostawcy - nie zmieniaj). Waga w KILOGRAMACH, kod pocztowy bez myślnika ({@code 00950}).
 * Zwraca numer przesyłki, a odrzucenie zgłasza wyjątkiem {@link DpdRejectedException}.
 */
public interface DpdClient {
    String register(DpdParcel parcel);
}
