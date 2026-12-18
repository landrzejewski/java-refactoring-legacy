# m7/s03 – Składanie zamówienia: jedna metoda, trzy działy, podział odpowiedzialności

**Slajdy:** 7.3 (Odpowiedzialność jako powód zmiany · Podział odpowiedzialności (Break Responsibilities) · Granice podziału odpowiedzialności)
**Technika:** Extract Class (punkt 4.6), obiekt wyniku, wstrzyknięcie przez konstruktor; zasada jednej odpowiedzialności w ujęciu R. Martina
**Kod:** `start/OrderPlacement.java` · kontrakt (nie zmieniaj): `OrderPlacing`, `OrderRequest`, `RequestLine`, `Confirmation`, `PriceList`, `Stock`, `OrderStore`, `Mailer`, konstruktor `OrderPlacement(PriceList, Stock, OrderStore, Mailer)`
**Test:** `scripts/warsztat.sh test m7/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Zasada jednej odpowiedzialności w ujęciu Roberta Martina: moduł odpowiada przed **jednym aktorem**, czyli jedną grupą osób, która może zażądać jego zmiany. Odpowiedzialność wyznacza źródło zmian, a nie liczba czynności w kodzie.

Odpowiedzialności w istniejącej metodzie widać po trzech oznakach:

- komentarzach dzielących metodę na sekcje;
- grupach zmiennych używanych tylko w jednej części;
- zgłoszeniach z różnych działów, które w historii repozytorium dotyczą różnych fragmentów tej samej metody.

Każdą odpowiedzialność wydziela się do osobnej klasy (Extract Class), po jednej, z testami po każdej. W metodzie pierwotnej zostaje **kod koordynujący**: określa kolejność kroków i przekazuje wyniki, ale nie zawiera reguł. Gdy wydzielona część liczy kilka wartości potrzebnych dalej, zwraca je jako jeden **obiekt wyniku** (`Price`). Publiczny interfejs klasy pierwotnej się nie zmienia.

## Sytuacja

`OrderPlacement.place(request)` ma sekcje oznaczone komentarzami:

```java
// ===== walidacja (dział obsługi klienta) =====
// ===== cennik (dział finansów) =====
// ===== rezerwacja i zapis: jedna transakcja - albo oba, albo nic =====
// ===== wiadomość (dział marketingu) =====
BigDecimal sum = ...;      // suma liczona drugi raz
BigDecimal saved = ...;    // rabat liczony drugi raz
```

Finanse zmieniają rabat, obsługa klienta limit ilości, a marketing treść maila. Wszyscy edytują tę samą metodę i wchodzą sobie w drogę przy scalaniu. Gorzej: sekcja wiadomości liczy sumę i rabat po swojemu. Gdy finanse zmienią rabat tylko w swojej sekcji, mail pokaże inną kwotę niż potwierdzenie.

## Kroki

Różnice: `scripts/warsztat.sh diff m7/s03 0 1` itd.

0. **Najpierw kontrakt.** `OrderPlacementContractTest` zapisuje wszystkie skutki (rezerwacje, zwolnienia, zapis, mail) w jednym `EventLog`. Widać w nim kolejność skutków i granicę transakcji.
1. **`OrderValidator` (`step1`).** Sekcja walidacji trafia bez zmian do `OrderValidator.check(request)`. W `place` zostaje jedna linia.
   **Dlaczego:** najprostsza sekcja na początek. Nie zwraca wartości i nie ma zależności.
2. **`Pricing` i obiekt wyniku `Price` (`step2`).** Sekcja cennika trafia do `Pricing.priceOf(request)`, który zwraca `Price(net, discount, total)`. Zapis i potwierdzenie biorą `price.total()`. Sekcja wiadomości jeszcze liczy po swojemu.
   **Dlaczego:** cennik wylicza trzy wartości potrzebne dalej. Obiekt wyniku sprawia, że koordynator nie musi ich liczyć ponownie.
3. **`OrderNotifier` dostaje `Price` (`step3`).** Sekcja wiadomości trafia do `OrderNotifier.orderPlaced(request, price)`. Drugie liczenie sumy i rabatu znika, bo mail korzysta z `price.total()` i `price.discount()`.
   **Dlaczego:** każda wartość ma teraz jedno miejsce obliczenia. Bez tego podział utrwaliłby powtórzenie wiedzy (punkt 7.4).
4. **Wstrzyknięcie przez konstruktor (`step4`).** Pakietowy konstruktor przyjmuje `OrderValidator`, `Pricing`, `OrderNotifier`, `Stock` i `OrderStore`, a publiczny deleguje do niego. Blok transakcji staje się metodą `reserveAndSave`. `place` ma pięć linii i tylko koordynuje.
   **Dlaczego:** części można podmienić i testować osobno. Klienci wołają ten sam publiczny konstruktor.

## Na co uważać

- **Kolejność skutków.** Mail był wysyłany dopiero po udanej wycenie i zapisie. Ruch: koordynator wysyła „dziękujemy, przyjęliśmy zamówienie” na początku albo rezerwuje towar przed wyceną. Łapią to `unknownSkuStopsBeforeAnyEffect` (nieznany SKU: zero skutków) i `confirmationAndEffectsInOrder` (pełna kolejność).
- **Nie dziel transakcji.** Rezerwacja i zapis kończą się razem powodzeniem albo razem niepowodzeniem. Ruch: wydzielić „magazyn” do klasy wołanej po zapisie albo przenieść zapis do `Pricing`. Brak towaru zostawiłby wtedy zapisane zamówienie bez towaru. Łapią to `reservationFailureRollsBack` i `storeFailureRollsBack`.
- **Każda wartość w jednym miejscu.** Ruch: w kroku 3 przenieść sekcję wiadomości z jej własnym liczeniem sumy. Dziś wynik jest ten sam, ale reguły rozjadą się przy pierwszej zmianie rabatu. `messageShowsTheConfirmedTotal` pilnuje, że mail pokazuje kwotę z potwierdzenia.
- **Nie dziel za drobno.** `reserveAndSave` nie dostała własnej klasy, bo nie ma własnego aktora. Klasa z jedną linią rozprasza przebieg tak samo jak metoda na 80 linii. Granica jest tam, gdzie zmienia się źródło zmian.

## Testy

- `OrderPlacementContractTest` (abstrakcyjny) w trzech grupach `@Nested`: udane zamówienie, odrzucone żądanie, transakcja. Asercje porównują pełną listę skutków z `EventLog`, a nie tylko wynik.
- `StartTest` … `Step4Test` tworzą `OrderPlacement` tym samym publicznym konstruktorem. Ten sam zestaw przechodzi dla wszystkich wariantów.

## Efekt

Zmiana rabatu to zmiana w `Pricing`, zmiana limitu ilości to zmiana w `OrderValidator`, a nowa treść maila to zmiana w `OrderNotifier`. Każdy dział ma swoją klasę, a konflikty przy scalaniu znikają. Kolejność kroków i granicę transakcji widać w pięciu liniach `place`.

## Pytanie kontrolne

Po czym poznać, że dwie części metody to różne odpowiedzialności, a nie tylko różne czynności? Dlaczego rezerwacja i zapis nie dostały osobnych klas?
