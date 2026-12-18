# m9/s06 – Moduły bez wspólnych importów, za to ze wspólnymi tabelami: jeden właściciel na tabelę

**Slajdy:** 9.6 (Granice modułów we wspólnej bazie danych · Własność danych · Wzorce modularności przy jednej bazie)
**Technika:** właściciel tabeli, odczyt przez interfejs (model opublikowany), schemat na moduł; Integration Database (Fowler) jako stan wyjściowy
**Kod:** `start/Database.java`, `start/orders/OrderService.java`, `start/loyalty/LoyaltyService.java`, `start/reports/ReportService.java` · kontrakt (nie zmieniaj): `ShopOperations`, konstruktor `ShopApp()`
**Test:** `scripts/warsztat.sh test m9/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Moduły bez wspólnych importów mogą być mocno sprzężone przez wspólne tabele. Fowler nazywa bazę, która służy kilku modułom za punkt integracji, **bazą integracyjną** (Integration Database). Typowe objawy:

- reguła naliczania punktów leży w module zamówień, który zapisuje tabelę punktów;
- program lojalnościowy zmienia status zamówień;
- raport zna nazwy kolumn i kody statusów.

Zmiana kolumny w `orders` psuje wtedy moduł, który w kodzie wyglądał na niezależny.

Rozwiązanie nie wymaga osobnych serwerów baz. Wymaga **jednego właściciela każdej tabeli**: tylko on ją zmienia i zna jej strukturę. Przejście ma trzy kroki w ustalonej kolejności:

1. **Zapis tylko przez właściciela.** Ten krok jest pierwszy, bo dane psują niekontrolowane zapisy.
2. **Odczyt przez właściciela.** Inni dostają rekordy modelu opublikowanego i nie znają kolumn ani kodów.
3. **Schemat i użytkownik bazy na moduł.** Naruszenie granicy kończy się błędem uprawnień przy pierwszym zapytaniu, a nie dopiero w przeglądzie kodu.

Do wyboru są też inne wzorce: opublikowany widok SQL, tabela odczytowa aktualizowana zdarzeniami (punkt 9.8). Na granicy modułów nie stosuje się kluczy obcych, wystarczy sam identyfikator. Zapytanie `JOIN` między tabelami dwóch modułów jest zależnością, której nie wykryje ani analiza kodu, ani test architektury. Zastępuje się je złożeniem danych w kodzie albo tabelą odczytową.

## Sytuacja

`Database` to baza w pamięci: tabela jest mapą wierszy, a wiersz mapą kolumn. Każdy moduł dostaje całą bazę:

```java
order.put("status", "P");                                          // OrderService
db.table("loyalty_points").computeIfAbsent(customerId, ...)        // OrderService pisze tabelę lojalności
order.put("status", "L");                                          // LoyaltyService pisze tabelę zamówień
case "P" -> "PAID";                                                 // ReportService zna kody statusów
db.table("loyalty_points").get(order.get("customer_id"))           // ReportService robi JOIN
```

`SourceDependencies` nie widzi tu żadnej zależności między modułami (`StartTest`, `dependenciesAreVisibleInCode`). Gdy zespół zamówień zechce zmienić kody statusów albo nazwę kolumny `total`, nie wie, że zepsuje lojalność i raport.

## Kroki

0. **Przeczytaj `TableOwnershipContractTest`.** Testy zachowania są wspólne dla wszystkich wariantów. Grupa „własność tabel” to macierz „moduł zna tabelę” zbudowana z literałów nazw tabel, prowadzona jako zapadka. `StartTest` pokazuje stan wyjściowy: cztery naruszenia i zero zależności w kodzie.
1. **Zapisy tylko przez właściciela (`step1`).** Reguła punktów przechodzi do `LoyaltyService.awardFor(customerId, total)`, a zamówienia ją wołają. Lojalność nie zapisuje już statusu, tylko woła `OrderService.markPaidWithPoints(orderId)`.
   **Dlaczego:** niekontrolowane zapisy psują dane, więc idą pierwsze. Zależność przenosi się z bazy do kodu i zaczyna być widoczna w importach. Widać też cykl `orders <-> loyalty`, który dotąd był ukryty w tabelach. Usuwa go dopiero komunikacja zdarzeniami (m9/s08). Kolejność etapów omawia slajd 9.9.
2. **Odczyty przez model opublikowany (`step2`).** Moduł zamówień publikuje `OrderSummary` i `OrderStatus`. Kody `N`, `P` i `L` zna tylko jego prywatna metoda `statusOf`. Lojalność czyta zamówienie przez `orders.summary(id)`. Raport składa dane w kodzie z `orders.summaries()` i `loyalty.balanceOf(...)` zamiast robić `JOIN`.
   **Dlaczego:** od teraz zmiana kodów statusów albo kolumn w `orders` dotyczy tylko modułu zamówień. Moduły odwołują się do siebie przez identyfikatory (`customerId`) i niezmienne rekordy.
3. **Schemat na moduł (`step3`).** `Database.schemaFor(module)` zwraca `Schema` z dostępem tylko do tabel modułu. Sięgnięcie po cudzą tabelę rzuca `AccessDenied` z treścią `loyalty has no access to table orders`. Raport nie dostaje żadnej tabeli.
   **Dlaczego:** granica pilnowana dyscypliną zostaje przekroczona przy pierwszym pilnym zadaniu. Uprawnienia w bazie wykrywają także to, czego nie widzi analiza kodu, na przykład `JOIN` w SQL.

## Na co uważać

- **Kolejność warunków przy przenoszeniu sprawdzeń.** Po kroku 1 kusi myśl „status sprawdzi i tak `markPaidWithPoints`, usuńmy sprawdzenie z lojalności”. Wtedy:
  - klient bez punktów dostanie `not enough points` zamiast `order O-1 is not new`;
  - klient z punktami straci je przed wyjątkiem z modułu zamówień.

  Wykrywa to `paidOrderIsRejectedBeforePointsAreChecked`.
- **Reguła przenoszona bez zmian.** `orderTotal.intValue() / 10` obcina grosze. Zapis z `setScale(0, HALF_UP)` albo `divide` z zaokrągleniem przyzna 10 punktów za 99,99 zł. Wykrywa to `pointsForEveryFullTenZloty`.
- **Zapis przez „interfejs”, który jest tylko zakamuflowanym `update`.** Operacja `orders.setStatus(id, "L")` zamiast `markPaidWithPoints(id)` przenosi kod statusu do lojalności i nic nie ukrywa (slajd 9.3: interfejs `find`/`save`/`update` to dostęp do danych pod inną nazwą). Testy tego nie wykryją: zachowanie jest takie samo, a nazwa tabeli w lojalności się nie pojawia. Zdradza to literał `"L"` w module lojalności, który trzeba wyłapać w przeglądzie kodu.
- **`JOIN` po cichu.** Raport, który „dla wydajności” wraca do czytania obu tabel, przechodzi testy zachowania. Od kroku 2 zatrzymuje go zapadka (`reports -> loyalty_points` i `reports -> orders` nie ma już w stanie bazowym), a w kroku 3 także `AccessDenied`.
- **Klucz obcy między modułami.** Rekord `OrderSummary` niesie `customerId`, a nie obiekt klienta ani wiersz punktów. Test `modulesUseOnlyPublishedTypes` dopuszcza tylko wejścia modułów i model opublikowany.
- **Narzędzie ma ograniczenia.** Macierz `TableAccess` szuka literałów nazw tabel. Nazwa sklejona z kawałków albo przeczytana z konfiguracji ją oszuka. W prawdziwym systemie tę samą rolę pełnią uprawnienia w bazie (krok 3).

## Testy

- `TableOwnershipContractTest` (abstrakcyjny) sprawdza:
  - numerację zamówień, punkty za płatność kartą (granica 99,99/100), odrzucenie ponownej płatności i nieznane zamówienie;
  - płatność punktami: koszt, zaokrąglenie w górę, brak punktów, kolejność warunków;
  - pełny tekst raportu.

  Te testy są identyczne we wszystkich wariantach.
- Grupa „własność tabel” sprawdza cztery rzeczy:
  - zapadkę cudzych tabel (hook `foreignTables`);
  - znajomość kodów statusów przez raport (hook `reportsKnowStatusCodes`);
  - zależności widoczne w kodzie (hook `codeDependencies`), czyli w start pusty zbiór mimo sprzężenia;
  - listę dozwolonych typów między modułami.

  Wartości bazowe nadpisują `StartTest` i `Step1Test`.
- `Step3Test` ma trzy dodatkowe testy uprawnień schematu (`AccessDenied`). Istnieją tylko w kroku 3, bo dopiero tam pojawia się `Schema`.

## Efekt

Każda tabela ma jednego właściciela. Zmiana kolumn albo kodów w `orders` dotyczy tylko modułu zamówień, a reguła punktów jest w lojalności. Zależności między modułami są widoczne w kodzie, łącznie z cyklem, który następna scena zamieni na zdarzenie. Naruszenie granicy kończy się błędem przy pierwszym zapytaniu.

## Pytanie kontrolne

Czy brak wspólnych importów oznacza, że moduły są niezależne? Co w tej scenie pokazał `StartTest`?
