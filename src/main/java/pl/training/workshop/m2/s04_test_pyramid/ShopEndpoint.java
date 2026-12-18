package pl.training.workshop.m2.s04_test_pyramid;

/**
 * Kontrakt sceny: punkt końcowy sklepu przyjmujący żądanie tekstowe, np.
 * {@code ORDER;jan@example.com;A-100x2,C-300x1}. Odpowiedź: {@code OK <id> <kwota>} albo {@code ERR <powód>}.
 * Nie zmieniaj.
 */
public interface ShopEndpoint {
    String handle(String request);
}
