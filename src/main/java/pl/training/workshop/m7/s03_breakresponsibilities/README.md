# Moduł 7, scena s03. Break Responsibilities - walidacja, wycena, powiadomienie

**Technika:** Break Responsibilities, Extract Class · **Slajdy:** 7.3, 9.2
**Kod:** `start/BookingDesk.java` · **Test:** `scripts/warsztat.sh test m7/s03` (albo ⌃R w IntelliJ na `S03EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s03”

## Teoria

Zasada jednej odpowiedzialności w ujęciu Roberta Martina mówi, że moduł odpowiada przed jednym aktorem, czyli przed jedną grupą osób, która może zażądać jego zmiany. Odpowiedzialność to więc **powód zmiany**, a nie liczba metod czy linii. Metoda, która waliduje zamówienie, liczy cenę i wysyła wiadomość, ma trzy odpowiedzialności, jeśli reguły ustalają trzy różne działy.

Odpowiedzialności w istniejącym kodzie zdradzają: komentarze dzielące metodę na sekcje, grupy zmiennych używane tylko w jednej części i historia zgłoszeń z różnych źródeł, które dotykają różnych fragmentów tej samej metody. Każdą odpowiedzialność wydziela się do osobnej klasy (Extract Class), po jednej na raz. W metodzie pierwotnej zostaje kod koordynujący: kolejność kroków i przekazywanie wyników, bez reguł.

Granice: koordynator musi zachować kolejność efektów i nie może rozciąć operacji, które dotąd udawały się albo nie udawały razem. Każda wartość ma jedno miejsce, w którym jest liczona. Podział zbyt drobny (klasy po jednej linii) rozprasza logikę tak samo jak jedna długa metoda.

## Sytuacja

`BookingDesk.book` w jednej metodzie:

- waliduje prośbę (e-mail, lista miejsc, format numeru miejsca) - reguły działu obsługi klienta,
- wycenia miejsca (cena formatu, dopłata 10.00 za miejsce VIP) - reguły działu finansów,
- wysyła potwierdzenie do `Outbox` - treść ustala marketing.

Komentarze `// walidacja`, `// wycena`, `// powiadomienie` wyznaczają klastry. Zmienna `vipSeats` powstaje w wycenie, a potrzebuje jej dopiero powiadomienie. Zmiana treści maila wymaga edycji metody, w której leży też cennik, więc zgłoszenia różnych działów zderzają się w tych samych liniach.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s03 0 1` (0 = start).

1. **Extract Class - walidacja (`step1`).** Blok walidacji trafia do `BookingValidator.firstError()`, który zwraca `Optional` z komunikatem pierwszego błędu.
   **Dlaczego:** walidacja nie zależy od reszty, więc to najbezpieczniejszy pierwszy wycinek. Kolejność kontroli zostaje, więc dla prośby z dwoma błędami komunikat jest ten sam.
2. **Extract Class - wycena z wynikiem jako rekord (`step2`).** Blok wyceny trafia do `TicketPricer.price()`, który zwraca rekord `Pricing(total, vipSeats)`.
   **Dlaczego:** wycena liczy dwie wartości, z których druga jest potrzebna dopiero w powiadomieniu. Obiekt wyniku zamiast ponownego liczenia `vipSeats` w powiadomieniu: każda wartość ma jedno źródło.
3. **Extract Class - powiadomienie, `BookingDesk` jako koordynator (`step3`).** Treść i wysyłka trafiają do `BookingNotifier`. `book()` ma siedem linii: waliduj, wyceń, powiadom, zwróć wynik.
   **Dlaczego:** każdy dział ma teraz własną klasę. Publiczny konstruktor `BookingDesk(Outbox)` i metoda `book` są bez zmian, więc klienci niczego nie zauważą.

## Na co uważać

- Zmiana kolejności efektów: wiadomość może wyjść dopiero po udanej walidacji i wycenie, dokładnie raz. Test sprawdza skrzynkę także dla błędów (ma zostać pusta).
- Zmiana kolejności kontroli w walidatorze zmienia komunikat dla prośby, która narusza dwie reguły (przypadek "niepoprawny e-mail ma pierwszenstwo").
- Liczenie `vipSeats` drugi raz w `BookingNotifier` zamiast wziąć je z `Pricing`: podział wprowadziłby duplikację wiedzy.
- Rozbijanie dalej na klasy po jednej linii. Granica ma sens tam, gdzie zmienia się źródło zmian.

## Testy

- `S03EquivalenceTest` - start i trzy kroki zwracają ten sam wynik i zostawiają tę samą zawartość `Outbox`: dwie poprawne rezerwacje (z VIP i bez), zły e-mail (ma pierwszeństwo przed brakiem miejsc), brak miejsc i niepoprawne miejsce. Dla błędów skrzynka ma zostać pusta.

## Efekt

`step3/BookingDesk.book` tylko koordynuje trzy klasy, z których każda ma jednego właściciela biznesowego. Zmiana cennika dotyka `TicketPricer`, zmiana treści maila `BookingNotifier`, a programiści pracujący nad zgłoszeniami różnych działów nie zmieniają już tych samych linii.
