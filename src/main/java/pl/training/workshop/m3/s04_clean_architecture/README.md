# m3/s04 – Kontroler z regułą, SQL i pocztą: przypadek użycia, porty, adaptery i korzeń kompozycji

**Slajdy:** 3.4 (Reguła zależności w czystej architekturze · Architektura heksagonalna · Architektura cebulowa · Wspólna reguła trzech podejść · Elementy struktury aplikacji · Korzeń kompozycji · Wydzielenie przypadku użycia z kontrolera · Koszty i egzekwowanie granic architektury)
**Technika:** Extract Class (przypadek użycia), Extract Interface (porty), Move Class (adaptery), Composition Root (Seemann); zapadka w teście architektury (punkt 8.5)
**Kod:** `start/web/OrderController.java` · kontrakt (nie zmieniaj): `OrderEndpoint`, `Jdbc`, `Smtp`, `ShopApplication.compose(Jdbc, Smtp)`
**Test:** `scripts/warsztat.sh test m3/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Czysta architektura** (Martin) to koncentryczne kręgi: encje, przypadki użycia, adaptery oraz frameworki i sterowniki. Obowiązuje w niej **reguła zależności**: zależności w kodzie źródłowym prowadzą wyłącznie do środka. Gdy przypadek użycia musi zapisać zamówienie, używa interfejsu ze swojego kręgu (DIP). Przez granice przechodzą proste struktury danych, a wiersze bazy i obiekty HTTP zostają na zewnątrz.

**Architektura heksagonalna** (Cockburn, 2005) dzieli aplikację na wnętrze i otoczenie połączone **portami**:

- porty wejściowe mówią, czego otoczenie może żądać;
- porty wyjściowe mówią, czego aplikacja potrzebuje;
- adapter łączy konkretną technikę z portem.

Kontroler HTTP i test mogą być dwoma adapterami tego samego portu. **Architektura cebulowa** (Palermo, 2008) ma w środku model dziedziny, a baza danych jest w niej szczegółem zewnętrznym. Wszystkie trzy podejścia opierają się na jednej regule: **kod reguł nie zależy od kodu technicznego**. Architekturę wyznacza kierunek zależności, a nie nazwy katalogów.

**Korzeń kompozycji** (Seemann) to jedno miejsce blisko startu, które tworzy obiekty i je łączy. Jako jedyne zna konkretne klasy wszystkich kręgów. **Service Locator** ukrywa zależności, bo nie widać ich w konstruktorze.

**Koszty.** Porty i adaptery dodają typy. Opłacają się, gdy są istotne reguły i skutki zewnętrzne (płatności, powiadomienia). W prostym CRUD zwiększają ilość kodu bez zysku. **Granica, której nikt nie sprawdza, przestaje obowiązywać.** Sprawdza ją test architektury, moduły Maven albo JPMS, a w istniejącym kodzie **zapadka**: znane naruszenia są zapisane, a nowe blokowane.

## Sytuacja

Kontroler jest dokładnie taki jak na slajdzie (bez Springa, `@RequestBody Map` to `Map<String, String>`):

```java
public String create(Map<String, String> body) {
    BigDecimal total = new BigDecimal(body.get("amount")).multiply(VAT_FACTOR);  // reguła
    long id = jdbc.insert("INSERT INTO orders ...", body.get("email"), total);
    smtp.send(body.get("email"), "Zamówienie " + id + " na kwotę " + total);
    return "201 " + id;
}
```

Regułę cenową da się sprawdzić tylko przez metodę kontrolera, czyli razem z bazą i pocztą. Sklep chce przyjmować zamówienia także z kolejki. To samo zachowanie trzeba by dziś skopiować do drugiego „kontrolera”.

## Kroki

Kroki są takie jak na slajdzie. Różnice: `scripts/warsztat.sh diff m3/s04 0 1` (0 = start).

0. **Test charakteryzujący (punkt 2.7).** `savesThenNotifiesWithExactText` utrwala odpowiedź, wiersz, kolejność i dokładną treść wiadomości, razem z kwotą `123.0000`.
1. **Wydziel przypadek użycia `PlaceOrder` (`step1`).** Reguła i kolejność kroków przechodzą do `place(email, amount)`. Kontroler tylko tłumaczy żądanie na wywołanie, a wynik na odpowiedź.
   **Dlaczego:** reguła przestaje zależeć od HTTP. Drugi adapter wejściowy (kolejka) wywoła ten sam przypadek użycia.
2. **Porty obok przypadku użycia (`step2`).** Powstają `OrderRepository` („zapisz zamówienie”) i `CustomerNotifier` („powiadom klienta”) oraz adaptery `JdbcOrderRepository` i `SmtpCustomerNotifier`. Konstruktor wygody `PlaceOrder(Jdbc, Smtp)` zostaje, więc kontroler się nie zmienia.
   **Dlaczego:** od teraz przypadek użycia można testować z adapterami w pamięci (`placeOrderWithInMemoryAdapters`). Test jest adapterem.
3. **Przenieś adaptery i kontroler do `adapter`, a przypadek użycia i porty do `core` (`step3`).** Test architektury pokazuje naruszenia: konstruktor wygody sprawia, że `core` importuje adaptery i zna `Jdbc`/`Smtp`. **Zapisujemy je w stanie bazowym zapadki** (`Step3Test.knownViolations()`), zamiast udawać, że ich nie ma.
   **Dlaczego:** przeniesienie bez zmiany logiki to jeden bezpieczny ruch. Zapadka blokuje nowe naruszenia, zanim usuniemy stare.
4. **Korzeń kompozycji (`step4`).** `ShopApplication.compose` tworzy adaptery, przypadek użycia i kontroler. Kontroler dostaje `PlaceOrder` przez konstruktor, a konstruktor wygody znika. Stan bazowy zapadki jest pusty i zapadka **wymaga** jego wyczyszczenia.
   **Dlaczego:** tylko korzeń zna konkretne klasy (`onlyCompositionRootCreatesAdapters`). Reguła zależności obowiązuje bez wyjątków.

## Na co uważać

- **„Poprawka” przy okazji.** `total.setScale(2)` w przypadku użycia wygląda niewinnie, ale zmienia treść wiadomości do klienta. Wykrywa to test `savesThenNotifiesWithExactText`. To osobna decyzja, osobny commit i osobny test.
- **Kolejność skutków.** Najpierw zapis, potem wiadomość, bo wiadomość zawiera identyfikator z bazy. Zamiana kolejności przy wydzielaniu portów zostanie wykryta.
- **Katalogi to nie architektura.** Po kroku 3 są katalogi `core` i `adapter`, a reguła zależności dalej nie obowiązuje. Pokazuje to dopiero test, nie struktura katalogów.
- **Nowe naruszenie i zapadka.** Na sali dopisz w `step4/core/PlaceOrder.java` import czegokolwiek z `adapter`. `dependencyRule` padnie z listą „Nowe naruszenia”. Zapadka działa w obie strony: dopisz w `Step4Test.knownViolations()` stary wpis ze stanu bazowego kroku 3 (np. `core -> adapter`), a test padnie z komunikatem „Naruszenia już naprawione”. Usunięcie wpisu ze stanu bazowego w `Step3Test` kończy się natomiast listą „Nowe naruszenia”, bo naruszenie wciąż jest w kodzie.
- **Ograniczenia narzędzia.** `SourceDependencies` czyta tekst źródeł. W `start`–`step2` nie ma jeszcze modułu `core`, więc test nie ma czego sprawdzać. Reguła siedząca w kontrolerze jest dla niego niewidoczna. W projekcie tę pracę wykonują ArchUnit, moduły Maven albo JPMS.

## Testy

- `OrderEndpointContractTest`:
  - odpowiedź `201`;
  - dokładna treść i kolejność skutków;
  - reguła zależności z zapadką (`Ratchet.check`, stan bazowy z hooka `knownViolations()`).
- Od `Step2Test` jest dodatkowy test przypadku użycia z adapterami w pamięci. `Step4Test` sprawdza też, że adaptery tworzy tylko korzeń kompozycji.
- Podklasy od `step2` importują typy wariantu (`PlaceOrder` i porty), bo te typy powstają dopiero w tym kroku.

## Efekt

Reguła cenowa jest testowana bez bazy i poczty. Adapter kolejki to nowa klasa w `adapter`, która woła `PlaceOrder`. Wymiana poczty to nowy adapter i jedna linia w korzeniu kompozycji. Granicę pilnuje test, a nie dobra wola.

## Pytanie kontrolne

Co odróżnia architekturę heksagonalną, cebulową i czystą, a co jest w nich wspólne? Jak sprawdzić automatycznie, że wspólna reguła obowiązuje?
