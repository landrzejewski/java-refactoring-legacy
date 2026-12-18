package pl.training.workshop.m6.s19_visitor.step3;

/**
 * Krok 3: zamknięta hierarchia - {@code sealed} (Java 17) zamiast {@code accept} i odwiedzającego.
 *
 * <p>{@code permits} wymienia wszystkie rodzaje pozycji. Dzięki temu {@code switch} po
 * {@code OrderItem} (dopasowanie wzorców, Java 21) wie, że trzy przypadki to komplet, i nie
 * potrzebuje {@code default}. Czwarty rodzaj dopisany do {@code permits} to błąd kompilacji w
 * każdym niekompletnym {@code switch} - ta sama ochrona co w odwiedzającym.
 *
 * <p>Ten krok to refaktoryzacja od wzorca: usuwamy Visitora, bo język daje to samo taniej.
 */
public sealed interface OrderItem permits TicketItem, SnackItem, VoucherItem {
}
