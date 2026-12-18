package pl.training.workshop.m8.s01b_strangler_fig;

/**
 * Kontrakt sceny: API sklepu widziane przez klientów (aplikację mobilną, partnerów). Odpowiedź to tekst
 * w ustalonym formacie - klienci go parsują i nie wiedzą o migracji. Nie zmieniaj.
 * Punkt wejścia wariantu: {@code ShopApplication.api(ShopDatabase db)}.
 */
public interface ShopApi {
    String handle(Request request);
}
