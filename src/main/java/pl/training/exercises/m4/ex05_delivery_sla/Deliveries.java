package pl.training.exercises.m4.ex05_delivery_sla;

import java.time.LocalDate;
import java.util.List;

/** Kontrakt ćwiczenia: moduł wysyłek widziany z zewnątrz (identyfikatory zamiast obiektów). Nie zmieniaj. */
public interface Deliveries {
    void addCarrier(String carrierId, int slaDays);

    /** Nowy cennik przewoźnika z innym czasem doręczenia. Dotyczy przesyłek nadanych od teraz. */
    void changeSla(String carrierId, int slaDays);

    void dispatch(String shipmentId, String carrierId, LocalDate dispatchedAt);

    void deliver(String shipmentId, LocalDate deliveredAt);

    /** Nieznana przesyłka: {@code false}. */
    boolean isLate(String shipmentId, LocalDate today);

    /** Spóźnione przesyłki z listy, w kolejności listy. Nieznane identyfikatory są pomijane. */
    List<String> lateShipments(List<String> shipmentIds, LocalDate today);
}
