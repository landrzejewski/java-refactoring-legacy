# m6/s14 – Rejestr stawek VAT jako zmienna globalna: usunięcie Singletona

**Slajdy:** 6.14 (Wzorzec Singleton i jego koszty · Ograniczenie liczby instancji Singletonem · Usunięcie Singletona (Inline Singleton) · Jedna instancja bez globalnego dostępu) oraz 6 („Przebieg refaktoryzacji do wzorca”, „Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca”)
**Technika:** Inline Singleton (Kerievsky) w odmianie „przekazanie instancji przez konstruktor”, korzeń kompozycji
**Kod:** `start/TaxRegistry.java`, `start/PriceCalculator.java`, `start/InvoiceService.java`, `start/AdminPanel.java`, `start/ShopAssembly.java` · kontrakt (nie zmieniaj): `ShopServices`, `TaxRates`, `GrossPrices`, konstruktor `ShopAssembly()`
**Test:** `scripts/warsztat.sh test m6/s14` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Singleton zapewnia, że klasa ma dokładnie jedną instancję, i daje globalny punkt dostępu `getInstance()`. Łączy więc **dwie niezależne decyzje**:

- ograniczenie liczby instancji dotyczy cyklu życia obiektu;
- globalny dostęp dotyczy tego, jak inne klasy obiekt otrzymują.

Druga decyzja jest kosztowna. Klasa wołająca `getInstance()` ma zależność niewidoczną w sygnaturze. Wywołanie statyczne nie jest szwem (2.8), więc test nie podstawi własnych stawek. Gdy stan singletonu się zmienia, testy wpływają na siebie, a wynik zależy od kolejności uruchamiania.

Kerievsky opisuje dwa kierunki. **Limit Instantiation with Singleton** stosuje się, gdy wiele równoważnych instancji ma zmierzony koszt, i tylko dla obiektu niezmiennego albo celowo współdzielonego; w Javie najlepiej jako jednoelementowy `enum` (Bloch) z konstruktorem wstrzykiwalnym u klientów. **Inline Singleton** to refaktoryzacja od wzorca: konstruktor z parametrem, stary konstruktor przekazuje `getInstance()`, klienci przełączani pojedynczo, instancja tworzona w korzeniu kompozycji, na końcu usunięcie `getInstance()`.

Usunięcie Singletona nie musi oznaczać wielu instancji. Liczbę instancji ustala korzeń kompozycji albo kontener DI (zasięg singletonowy). Znika tylko globalny dostęp.

## Sytuacja

`TaxRegistry` to klasyczny Singleton z leniwym `getInstance()`. Używają go w treści metod `PriceCalculator`, `InvoiceService` i `AdminPanel`:

```java
public BigDecimal grossPrice(String category, BigDecimal net) {
    BigDecimal rate = TaxRegistry.getInstance().rateFor(category);
    return net.add(net.multiply(rate)).setScale(2, RoundingMode.HALF_UP);
}
```

Panel administratora woła `reload(Map)` i nowe stawki działają od razu, bez restartu sklepu. Z `ShopAssembly` nie widać, że wszystkie serwisy zależą od rejestru. Test cen z inną stawką musi przeładować globalny rejestr, a potem po sobie posprzątać – inaczej następne testy liczą z jego stawkami.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s14 0 1` (0 = start).

0. **Najpierw testy i sprzątanie.** Przeczytaj `ShopServicesContractTest`, a szczególnie `@BeforeEach`/`@AfterEach restoreGlobalRates()`. W start i krokach 1–2 bez tego sprzątania test przeładowania zmieniłby wynik następnych testów. Zwróć uwagę na testy `Reload`: one pilnują, że przeładowanie widać natychmiast.
1. **Konstruktor z parametrem w `PriceCalculator` (`step1`).** `TaxRegistry` implementuje `TaxRates`. `PriceCalculator(TaxRates)` zapisuje zależność, a stary `PriceCalculator()` przekazuje `this(TaxRegistry.getInstance())`.
   **Dlaczego:** dotychczasowi klienci się nie zmieniają, a test może już podać własne stawki (`priceCalculatorWithTestRates`, pomijany w start).
2. **To samo dla `InvoiceService` (`step2`).**
   **Dlaczego:** jedna klasa na krok. Każde przełączenie to miejsce, w którym można przekazać migawkę zamiast rejestru, więc każde ma własny przebieg testów.
3. **Korzeń kompozycji (`step3`).** `ShopAssembly` tworzy jeden `TaxRegistry` (konstruktor staje się pakietowy) i przekazuje go do kalkulatora, faktur i panelu (`AdminPanel(TaxRegistry)`).
   **Dlaczego:** liczba instancji to teraz decyzja korzenia kompozycji. Dwa sklepy w jednym teście mają osobne rejestry – zmienia się wynik testu `reloadInOneShopAndPricesInAnother` (hook `sharesGlobalRegistry()`), bo przestał istnieć stan globalny. To jedyna zmiana obserwowalnego zachowania w tej scenie i jest świadoma: widzi ją tylko kod, który składa kilka sklepów w jednym procesie (aplikacja ma jeden korzeń kompozycji). Dlatego test nazywa ją jawnie hookiem, a w historii zmian zasługuje na osobny opis.
4. **Usunięcie `getInstance()` i starych konstruktorów (`step4`).** Znikają pole statyczne, `getInstance()` i bezargumentowe konstruktory trzech klas.
   **Dlaczego:** nikt już ich nie woła. Testy nie dzielą stanu, a sprzątanie w `@AfterEach` przestaje być potrzebne.

## Na co uważać

- **Migawka zamiast żywego obiektu zmienia zachowanie.** Rejestr jest przeładowywany w czasie działania. Naiwny ruch: stary konstruktor przekazuje niezmienną kopię stawek (`Map.copyOf(...)::get`) albo korzeń kompozycji przekazuje `Map` zamiast rejestru. Serwis liczy wtedy ze stawkami z chwili utworzenia. Łapią to `priceCalculatorSeesReloadedRates` i `invoiceServiceSeesReloadedRates` (próba pułapki w step1: oba testy przeładowania czerwone, a nieznana kategoria daje NPE zamiast IllegalArgumentException).
- **Jedna instancja dla wszystkich.** Osobny rejestr dla panelu i osobny dla serwisów sprawia, że przeładowanie „nie działa”. Łapie to `servicesShareOneRegistry`.
- **Stan globalny w testach.** Start i kroki 1–2 wymagają sprzątania w `@BeforeEach`/`@AfterEach`. To koszt globalnego dostępu, a nie wada testów.
- **Bezpieczeństwo wątkowe nie znika.** Leniwe `getInstance()` bez synchronizacji może utworzyć dwie instancje. Po usunięciu Singletona rejestr nadal jest współdzielony przez wątki, więc tabela jest niezmienna i podmieniana przez `volatile`.
- **Usunięcie Singletona to refaktoryzacja od wzorca.** Kierunek odwrotny (Limit Instantiation) ćwiczysz w `ex14`.

## Testy

- `ShopServicesContractTest` (abstrakcyjny) ma trzy grupy `@Nested`: stawki domyślne (z nieznaną kategorią), przeładowanie i stan globalny.
- Hook `priceCalculatorWith(TaxRates)` zwraca `null` w start, więc test z własnymi stawkami jest tam pomijany (`assumeTrue`). Od kroku 1 jest zielony.
- Hook `sharesGlobalRegistry()` zwraca `true` w start i krokach 1–2, a `false` w krokach 3–4. Test `reloadInOneShopAndPricesInAnother` rozgałęzia oczekiwanie: pokazuje, że od kroku 3 dwa sklepy w jednym procesie są niezależne.
- `Step4Test` ma dodatkowy test źródeł: żadna klasa kroku 4 nie zawiera `getInstance`.

## Efekt

Zależności są widoczne w konstruktorach. Test podaje własne stawki bez przeładowywania czegokolwiek. Liczbę instancji ustala `ShopAssembly` (albo kontener DI w zasięgu singletonowym), a przeładowanie z panelu nadal działa natychmiast dla wszystkich serwisów.

## Pytanie kontrolne

Singleton łączy dwie decyzje. Którą z nich usunęliśmy, a którą zachowaliśmy? Co by się stało, gdyby `ShopAssembly` przekazywał serwisom `Map.copyOf` stawek zamiast rejestru?
