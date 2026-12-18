package pl.training.workshop.m9.s07_aggregate;

/**
 * Szew testowy repozytorium: wywoływany tuż przed zapisem zamówienia, czyli między jego wczytaniem a zapisem.
 * Test podstawia tu „drugą sesję”, która w tej chwili zmienia to samo zamówienie. Tak deterministycznie,
 * bez wątków, odtwarzamy przeplot dwóch równoczesnych żądań (slajd 9.7, „Współbieżność i blokada optymistyczna”).
 */
@FunctionalInterface
public interface BeforeSave {
    BeforeSave NONE = orderId -> {
    };

    void beforeSave(String orderId);
}
