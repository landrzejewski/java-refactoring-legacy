package pl.training.workshop.m3.s03_cohesion_coupling;

/**
 * Kontrakt sceny: realizacja zamówień z trzech kanałów. Nie zmieniaj.
 *
 * <ul>
 *   <li>Wybór magazynu (sklep internetowy i telefon): pierwszy magazyn w regionie klienta, który ma całą
 *       ilość; jeśli żaden - magazyn centralny {@code CEN}. Gdy i tam brakuje: {@link InsufficientStock}.</li>
 *   <li>Marketplace: zawsze {@code CEN}.</li>
 *   <li>Cena: ilość x cena; stały klient ma 5% rabatu; zaokrąglenie HALF_UP do grosza.</li>
 * </ul>
 * Wynik: {@code "<id>: <magazyn> <ilość> x <sku> = <kwota>"}.
 */
public interface Fulfilment {
    /** Ustawienie stanu początkowego (do testów i importu). */
    void stock(String warehouse, String region, String sku, int quantity);

    String placeOnline(Order order);

    String placeByPhone(Order order);

    String importMarketplace(Order order);

    int available(String warehouse, String sku);
}
