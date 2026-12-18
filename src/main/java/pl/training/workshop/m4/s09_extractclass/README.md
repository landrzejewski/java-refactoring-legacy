# Moduł 4, scena s09. Extract Class - klient, płatność i klasa-worek

**Technika:** Extract Class, Move Field, Move Method · **Slajdy:** 4.6, 9.2
**Kod:** `start/Booking.java` · **Test:** `scripts/warsztat.sh test m4/s09` (albo ⌃R w IntelliJ na `S09EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s09”

## Teoria

Klasa zwykle zaczyna jako jedno pojęcie i z czasem przyjmuje kolejne zadania, aż łączy kilka pojęć. Sygnały: grupa pól i metod używanych razem, a rzadko z resztą klasy; dane, które zmieniają się razem; wspólny przedrostek w nazwach pól (`customerName`, `customerEmail`, `customerPhone`). Taka grupa to osobne pojęcie dziedziny, które nie dostało własnego typu.

Extract Class to decyzja projektowa: wydzielamy spójną grupę danych **i zachowania** z odrębnym powodem zmiany. Move Field i Move Method to tylko mechanika tej decyzji. Mechanika ze slajdu: utwórz klasę, daj starej klasie pole z obiektem nowej, przenoś pola po jednym z testem, potem przenieś metody, które działają tylko na tych polach.

Najczęstszy zły wynik to klasa-worek (Data Class): pola przeniesione, a logika dalej w klasie źródłowej, która sięga po dane przez gettery. Podział jest wtedy tylko formalny. Drugi błąd to referencja zwrotna z nowej klasy do starej, która tworzy cykl zależności.

## Sytuacja

`Booking` ma siedem pól i trzy powody zmiany: dane klienta i ich formatowanie, płatność (karta, status, maskowanie) oraz samą rezerwację (id, kwota):

```java
private final String customerName;
private final String customerEmail;
private final String customerPhone;
private final BigDecimal amount;
private String cardNumber;
private String paymentStatus = "NEW";

public String contact() {
    return customerName + " <" + customerEmail.trim().toLowerCase(Locale.ROOT) + ">, tel. "
            + formattedPhone();
}
```

Zmiana formatu telefonu, nowe wymagania bramki płatności i zmiana zasad rezerwacji trafiają do tego samego pliku.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s09 0 1` (0 = start).

1. **Extract Class: tylko dane klienta (`step1`). To celowo zły wynik pośredni.** Trzy pola `customer*` przechodzą do rekordu `Customer` (Extract Delegate, potem Convert to record). `Booking` ma jedno pole `customer`, a konstruktor i API są bez zmian. `contact` i `formattedPhone` zostają w `Booking` i czytają dane przez `customer.name()`, `customer.email()`, `customer.phone()`.
   **Dlaczego to pokazujemy:** tak wygląda Extract Class zatrzymane w połowie, a w prawdziwym kodzie bardzo często tak to się kończy. Test jest zielony, ale `Customer` nie ma ani jednej metody poza akcesorami (sprawdza to `S09StructureTest`). Dane się przeniosły, odpowiedzialność nie. Nie zatrzymujemy się tutaj.
2. **Move Method: zachowanie idzie za danymi (`step2`).** Treść `contact` trafia do `Customer.contactLine()` (Extract Method, potem Move Method), a za nią `formattedPhone`, które w `Customer` może być prywatne. `Booking.contact()` zostaje jako delegat, bo należy do publicznego API.
   **Dlaczego:** dopiero teraz `Customer` ma własną odpowiedzialność: wie, jak przedstawić klienta.
3. **Extract Class: płatność od razu z zachowaniem (`step3`).** `Payment` przejmuje numer karty, status oraz `pay` (jako `payWith`), `isPaid` i `maskedCard`, a nowa metoda `description()` daje tekst o płatności do `summary`. `Booking` deleguje.
   **Dlaczego:** tym razem dane i zachowanie przenosimy razem, bez złego etapu pośredniego. `Payment` nie zna `Booking`: numer rezerwacji dostaje jako tekst, potrzebny tylko do komunikatu błędu.

## Na co uważać

- **Klasa-worek:** dane przeniesione, logika w źródle przez gettery (krok 1). Drugi rodzaj worka to klasa `BookingDetails` na „wszystko, co nie pasuje”, bez spójności.
- Referencja zwrotna (`new Payment(this)`) tworzy cykl: żadnej z dwóch klas nie da się zmienić bez sprawdzenia drugiej. Lepiej przekazać wartość albo wąski interfejs.
- Dwa źródła prawdy: pole zostawione w `Booking` „na wszelki wypadek” obok kopii w nowej klasie.
- Zmiana publicznego API przy okazji (np. `booking.payment().payWith(...)` u klientów). To osobny krok.
- Kompromis w `Payment.payWith(card, bookingId)`: płatność zna jedno zdanie o rezerwacji, bo komunikat wyjątku musi zostać taki sam jak w start.

## Testy

- `S09EquivalenceTest` - to samo podsumowanie i te same komunikaty błędów po każdym kroku: rezerwacja nieopłacona (e-mail do normalizacji), opłacona kartą (telefon z prefiksem) i druga płatność odrzucona.
- `S09StructureTest` - struktura, której nie widać w wyniku: siedem pól w `start`, `Customer` bez zachowania w `step1` (dowód złego wyniku) i cztery pola w `step3` z `Customer.contactLine`.

## Efekt

W `step3` `Booking` ma cztery pola (`id`, `customer`, `amount`, `payment`) i składa rezerwację z dwóch spójnych części, z których każda ma jeden powód zmiany. Publiczne API działa jak wcześniej, jako fasada. Na później zostaje decyzja, czy klienci mają wołać `Customer` i `Payment` wprost.
