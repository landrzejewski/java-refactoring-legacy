# m7/s08 – Rezerwacja, która po cichu psuje stan magazynu: kontrole kontraktu

**Slajdy:** 7.8 (Projektowanie przez kontrakt · Kontrole kontraktu (Introduce Design by Contract Checks) · Naruszenie kontraktu a przewidziany wynik operacji)
**Technika:** Introduce Design by Contract Checks (B. Meyer, „Object-Oriented Software Construction”, rozdz. 11)
**Kod:** `start/StockItem.java`, `start/PreorderStockItem.java` · kontrakt (nie zmieniaj): `Stock`, `PreorderStock`, `InsufficientStock`, konstruktory `StockItem(String, int)` i `PreorderStockItem(String, int)`
**Test:** `scripts/warsztat.sh test m7/s08` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Projektowanie przez kontrakt traktuje operację jak umowę między klientem a dostawcą. Umowa ma trzy rodzaje warunków:

| warunek | znaczenie | kto odpowiada | jak zgłaszamy naruszenie |
| --- | --- | --- | --- |
| wstępny | prawdziwy w chwili wywołania | klient | `require` → `IllegalArgumentException` |
| końcowy | prawdziwy po zakończeniu operacji | dostawca | `ensure` → `IllegalStateException` |
| niezmiennik klasy | prawdziwy przed i po każdej operacji publicznej | klasa | `ensure` → `IllegalStateException` |

Typ wyjątku mówi, po której stronie leży błąd. Część zespołów zgłasza naruszenia warunków końcowych i niezmienników jako `AssertionError`, bo `IllegalStateException` w JDK zwykle znaczy „wywołanie w złym stanie obiektu”.

Kontrole dodaje się w kolejności: warunki wstępne, niezmienniki, warunki końcowe. Pierwsza grupa zmienia zachowanie dla błędnych wywołań, więc trafia do osobnego commita. Pozostałe nie zmieniają zachowania dla poprawnych danych, ale wykryją błąd przyszłej zmiany w chwili, w której powstanie.

Najważniejsze rozróżnienie: **brak towaru nie jest naruszeniem kontraktu**. Klient nie wie, ile sztuk zostało, dopóki nie spróbuje. To przewidziany wynik, zgłaszany wartością albo wyjątkiem dziedzinowym. Ujemna ilość to natomiast błąd programisty, którego klient mógł uniknąć.

## Sytuacja

```java
public void reserve(int quantity) {
    available = available - quantity;
    if (available < 0) {
        throw new RuntimeException("not enough stock for " + sku);
    }
}
```

- `reserve(-3)` po cichu **dodaje** trzy sztuki. Błąd w module zwrotów, który podał ilość ze złym znakiem, zawyża stan i nikt tego nie zauważa.
- `reserve(12)` przy stanie 10 rzuca wyjątek **po** zmianie pola. Obiekt zostaje ze stanem −2, a następna rezerwacja dostaje mylący błąd.
- Klient nie odróżni „pomyliłem się w wywołaniu” od „towaru zabrakło”: oba przypadki to ten sam `RuntimeException` albo brak błędu.

## Kroki

0. **Przeczytaj `StockContractTest`.** Testy w grupie „błędne wywołania” i „za mało towaru” przypinają obecne złe zachowanie w start (stan 13 po `reserve(-3)`, stan −2 po odmowie). Hooki `checksPreconditions()` i `reportsInsufficientStock()` przełączają oczekiwanie od kroku, który świadomie zmienia kontrakt.
1. **Pomocnik `Contracts` (`step1`).** `require` rzuca `IllegalArgumentException`, `ensure` rzuca `IllegalStateException`. `StockItem` jeszcze go nie używa.
   **Dlaczego:** nazwy `require` i `ensure` mówią czytelnikowi, kto zawinił, a jedna implementacja kontroli zastępuje rozproszone `if/throw`. Krok nie zmienia zachowania, więc wszystkie testy zostają zielone.
2. **Warunek wstępny (`step2`).** Pierwsza linia `reserve` to `require(quantity > 0, "quantity must be positive")`.
   **Dlaczego:** to już nie refaktoryzacja – osobny commit i osobny test. Wywołanie, które dotąd „działało”, teraz rzuca wyjątek, więc `Step2Test` włącza hook `checksPreconditions()`. Kontrola stoi przed jakąkolwiek zmianą pola, więc błędne wywołanie nie zostawia śladu.
3. **Przewidziany wynik i niezmiennik (`step3`).** Za duża ilość kończy się `InsufficientStock(sku, available, requested)` jeszcze przed obliczeniem nowego stanu. Nowy stan liczymy do zmiennej `next`, sprawdzamy `ensure(next >= 0, ...)` i dopiero potem przypisujemy pole.
   **Dlaczego:** to też zmiana zachowania (inny typ wyjątku, stan bez zmian po odmowie), więc osobny commit i hook `reportsInsufficientStock()`. Klient może teraz złapać `InsufficientStock` i zaproponować mniejszą ilość. Błędne wywołania (ilość zero albo ujemna) dalej kończą się `IllegalArgumentException`.
4. **Warunek końcowy (`step4`).** Zapamiętujemy `previous`, a po przypisaniu sprawdzamy `ensure(available == previous - quantity, ...)`.
   **Dlaczego:** dla poprawnych danych nic się nie zmienia, to czysta refaktoryzacja. Jeśli ktoś kiedyś „poprawi” odejmowanie, kontrola zgłosi błąd od razu w tej klasie, a nie trzy moduły dalej.

## Na co uważać

- **Brak towaru to przewidziany wynik, nie naruszenie kontraktu.** Naiwny ruch: `require(quantity <= available, ...)`. Klient dostaje wtedy `IllegalArgumentException` w zwykłym przebiegu sprzedaży, a obsługa „pokaż, ile zostało” wymaga łapania wyjątku od błędów programisty. Test `insufficientStock` oczekuje `InsufficientStock` z liczbami `available` i `requested`.
- **Warunki wstępne i niezmiennik nowego stanu sprawdzaj przed zmianą pól.** Naiwny ruch: zostawić `available -= quantity` i dopiero potem `if (available < 0) throw new InsufficientStock(...)`. Typ wyjątku jest właściwy, ale obiekt zostaje ze stanem ujemnym. Test `insufficientStock` sprawdza, że stan po odmowie to nadal 10. Warunek końcowy można sprawdzić dopiero po zmianie, i tylko on.
- **Granica należy do kontraktu.** `ensure(next > 0)` albo `if (quantity >= available)` odrzuca rezerwację ostatniej sztuki. Wyłapie to test `reservingLastUnitLeavesZero`. Z kolei `require(quantity >= 0)` przepuszcza zerową rezerwację, co wyłapie `zeroQuantity`.
- **`assert` nie chroni publicznego API.** Instrukcja `assert` działa tylko z opcją `-ea`. Maven Surefire domyślnie uruchamia testy z włączonymi asercjami (`enableAssertions=true`), a IntelliJ dodaje `-ea` do konfiguracji JUnit. Kontrola zapisana jako `assert quantity > 0` działa więc w testach: rzuca `AssertionError` i stan zostaje bez zmian, a test, który sprawdza tylko „wywołanie odrzucone, stan bez zmian”, byłby zielony. W produkcji JVM startuje bez `-ea` i ta sama linia w ogóle się nie wykona: `reserve(-3)` znów doda trzy sztuki. Testy tej sceny łapią taki ruch tylko dlatego, że oczekują konkretnego typu `IllegalArgumentException` (`negativeQuantity`, `zeroQuantity`, `negativeQuantityFollowsBaseContract`). Test `surefireRunsWithAssertionsEnabled` w `Step4Test` pokazuje, że w testach asercje są włączone. Dlatego `require` i `ensure` to zwykłe `if/throw`.
- **Podklasa a kontrakt (Liskov).** `PreorderStockItem` przyjmuje rezerwacje ponad stan, czyli osłabia wymaganie wobec klienta, i to jest dozwolone. Musi jednak zachować niezmiennik bazy `available() >= 0`. Naiwny ruch: odjąć całą ilość od stanu. Wyłapie to test `overReservationKeepsInvariant`. Podklasa nie może też wzmocnić warunku wstępnego, np. odrzucać ilości powyżej 100, bo klient klasy bazowej nie spodziewa się takiego błędu.
- **Niezmiennik dotyczy też konstruktora.** `new StockItem("X", -5)` nadal się udaje. Dodanie `require(available >= 0)` w konstruktorze to kolejna zmiana kontraktu: osobny krok, osobny test. W tej scenie jej nie robimy.

## Testy

- `StockContractTest` (abstrakcyjny) ma cztery grupy `@Nested`:
  - poprawne wywołania (w tym granica 0);
  - warunek wstępny (ilość ujemna i zero);
  - za mało towaru;
  - przedsprzedaż.
- Testy z grup „warunek wstępny” i „za mało towaru” rozgałęziają oczekiwanie hookami. W start i step1 przypinają obecne złe zachowanie. `Step2Test` włącza `checksPreconditions()`, a `Step3Test` i `Step4Test` włączają dodatkowo `reportsInsufficientStock()`. Każde przełączenie hooka to zmiana kontraktu w osobnym commicie.
- `Step1Test` ma dodatkowe testy pomocnika `Contracts`: typ wyjątku wskazuje stronę.
- `Step4Test` ma dodatkowy test, który pokazuje, że surefire uruchamia testy z `-ea`.

## Efekt

Błędne wywołanie kończy się natychmiast wyjątkiem, który wskazuje winnego, i nie zostawia śladu w stanie. Brak towaru to zwykły wynik z danymi do pokazania klientowi. Przyszła zmiana, która złamie niezmiennik albo warunek końcowy, zostanie zgłoszona w `StockItem`, a nie jako ujemny stan w raporcie magazynu tydzień później.

## Pytanie kontrolne

Dlaczego „brak środków na koncie” (tu: brak towaru) nie powinien być zgłaszany jako naruszenie warunku wstępnego, a ujemna kwota (tu: ilość) powinna?
