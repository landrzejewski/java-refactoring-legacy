# m4/s02 – Wycena hurtowa: nazwane zmienne i stałe w jednolinijkowej formule

**Slajdy:** 4.2 (Wyodrębnienie zmiennej · Moment i liczba obliczeń wyrażenia · Wyodrębnienie stałej · Stałe w Javie: niezmienność i wklejanie wartości)
**Technika:** wyodrębnienie zmiennej / Extract Variable, wyodrębnienie stałej / Extract Constant (Fowler, wyd. 2: Extract Variable, Replace Magic Literal)
**Kod:** `start/OrderPricer.java` · kontrakt (nie zmieniaj): `Pricing`, `OrderRequest`, `Customer`, `Quote`, `QuoteNumbers`, konstruktor `OrderPricer(QuoteNumbers)`
**Test:** `scripts/warsztat.sh test m4/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Wyodrębnienie zmiennej** przypisuje część złożonego wyrażenia do zmiennej lokalnej o nazwie mówiącej, czym ta część jest. Zmienna jest `final`, bo przechowuje jedną wartość. Gdy wyrażenie ma znaczenie w wielu metodach klasy, zamiast zmiennej wyodrębnia się metodę (Replace Temp with Query).

Zmienna jest obliczana **raz, w miejscu deklaracji**. W pierwotnym wyrażeniu ta sama część mogła być liczona później, kilka razy albo wcale. `&&`, `||` i `?:` liczą prawą stronę tylko wtedy, gdy jest potrzebna, i na tym opiera się ochrona przed `null`. Wyrażenie ze skutkiem ubocznym albo zależne od czasu zmienia przy wyodrębnieniu liczbę wywołań: dwa `clock.instant()` to dwie chwile, a dwa `nextInvoiceNumber()` to dwa zużyte numery.

**Wyodrębnienie stałej** zastępuje literał polem `static final` nazwanym według roli (`FREE_SHIPPING_MIN_ITEMS`, a nie `THREE`). Stała jest dobra dla wartości zmienianych razem z programem. Cennik czy limit ustalany przez dział sprzedaży, zmieniany bez wydania, należy do konfiguracji.

`final` zabrania tylko ponownego przypisania pola. `static final List<String> X = new ArrayList<>()` każdy może zmienić przez `add`. Kolekcje w stałych tworzy się jako niezmienne (`List.of`). Stałe typu prostego i `String` kompilator wkleja do klas klientów (JLS 13.1), więc zmiana wartości w bibliotece nie dociera do klientów bez ich ponownej kompilacji. Stałe `BigDecimal` są czytane w czasie działania.

## Sytuacja

`OrderPricer.quote` to formuła ze slajdu 4.2 w domenie sklepu: cena bazowa, rabat 5% od sztuk powyżej 500, dostawa 10% ceny bazowej z limitem 100 zł. Do tego rabat 2% dla stałego klienta i VAT dla krajów z listy.

```java
BigDecimal net = order.itemPrice().multiply(BigDecimal.valueOf(order.quantity()))
        .subtract(BigDecimal.valueOf(Math.max(0, order.quantity() - 500))
                .multiply(order.itemPrice()).multiply(new BigDecimal("0.05")))
        .add(order.itemPrice().multiply(BigDecimal.valueOf(order.quantity()))
                .multiply(new BigDecimal("0.1")).min(new BigDecimal("100")));
if (customer != null && customer.loyaltyPoints() > 1000) { ... }
public static final List<String> EU_COUNTRIES = new ArrayList<>(List.of("PL", "DE", "CZ", "SK"));
```

Dział sprzedaży pyta: „ile wynosi dostawa przy 300 sztukach i gdzie jest limit?”. Żeby odpowiedzieć, trzeba rozebrać wyrażenie na kartce. Zmiana stawki VAT wymaga znalezienia dwóch miejsc z `0.23`.

## Kroki

0. **Przeczytaj `PricingContractTest`.** Tabela 100/500/501/2000 sztuk pilnuje granic formuły. `guestDoesNotThrow` i `quoteNumberIsDrawnOnce` to pułapki tego slajdu.
1. **Zmienne formuły (`step1`).** Zaznacz `order.itemPrice().multiply(...quantity())`, ⌥⌘V, `basePrice`, i zaznacz „Replace all 2 occurrences”. Potem ⌥⌘V dla `quantityDiscount` i `shipping`. Oznacz zmienne `final`.
   **Dlaczego:** każda część dostaje nazwę z języka działu sprzedaży, a wartości pośrednie widać w debugerze. Dwa wystąpienia ceny bazowej to to samo czyste wyrażenie, więc jedno obliczenie zamiast dwóch niczego nie zmienia.
2. **Stały klient (`step2`).** Zaznacz **cały** warunek `customer != null && customer.loyaltyPoints() > 1000`, ⌥⌘V, `loyal`.
   **Dlaczego:** nazwa mówi, o jaką regułę chodzi. Ochrona przed `null` i odczyt punktów lądują w jednym wyrażeniu, więc `&&` nadal chroni gościa.
3. **Stałe (`step3`).** ⌥⌘C na `new BigDecimal("0.23")` z opcją zastąpienia obu wystąpień: `VAT_RATE`. Dalej `BULK_THRESHOLD`, `BULK_DISCOUNT_RATE`, `SHIPPING_RATE`, `SHIPPING_CAP`, `LOYALTY_MIN_POINTS`, `LOYALTY_PRICE_FACTOR`.
   **Dlaczego:** stawka VAT ma jedno miejsce definicji, a wyszukanie nazwy stałej pokazuje cały zależny kod. `BigDecimal` w stałej tworzymy z napisu, jak w literale.
4. **Niezmienna lista krajów (`step4`).** `EU_COUNTRIES = List.of("PL", "DE", "CZ", "SK")`.
   **Dlaczego:** `final` przy `ArrayList` nic nie chronił. **To już nie refaktoryzacja – osobny commit i osobny test:** `EU_COUNTRIES.add(...)` dotąd działało, teraz rzuca `UnsupportedOperationException`. Przed tym krokiem sprawdza się (⌥F7), czy nikt nie dopisuje krajów w czasie działania.

## Na co uważać

- **Odczyt przed ochroną.** `int points = customer.loyaltyPoints();` nad warunkiem `customer != null && points > 1000` wykonuje odczyt przed sprawdzeniem `null`. Łapie to `guestDoesNotThrow` (próba: NPE w `step2`).
- **Replace Temp with Query dla wyrażenia ze skutkiem.** `number` wygląda na kandydata do metody `quoteNumber()`, ale każde wywołanie `numbers.next()` zużywa numer. Po zamianie etykieta i wycena dostają dwa różne numery. Łapie to `quoteNumberIsDrawnOnce` (próba: 2 zużyte numery zamiast 1). Ta sama pułapka działa w drugą stronę przy wklejaniu zmiennej (4.3).
- **Stała z innej postaci literału.** `new BigDecimal(0.23)` to nie `new BigDecimal("0.23")`. W tej scenie testy tego nie złapią: każda kwota jest na końcu zaokrąglana do groszy (`setScale(2, HALF_UP)`), co ukrywa różnicę na 17. miejscu po przecinku (sprawdzone: 253.00, 1353.00, 215.60 i 1101.90 wychodzą tak samo). Dlatego stałą tworzy się z napisu z zasady, nie dopiero po czerwonym teście. Scena, w której ta różnica zmienia wynik, to s10 (4.10).
- **Nazwa według wartości.** `FIVE_HUNDRED` zamiast `BULK_THRESHOLD` nic nie mówi i kłamie po pierwszej zmianie progu.
- **`final` to nie niezmienność.** Zmiana na `List.of` zmienia zachowanie, dlatego jest ostatnim, osobnym krokiem z własnym testem.

## Testy

`PricingContractTest` (abstrakcyjny, 10 testów) przechodzi dla `start` i każdego kroku:

- tabela netto dla 100/500/501/2000 sztuk (`@ParameterizedTest`): limit dostawy osiągnięty dokładnie przy 500, rabat od 501. sztuki;
- granica stałego klienta (1000 vs 1001 punktów), gość bez NPE;
- VAT dla kraju z listy i brak VAT poza nią;
- jeden numer na wycenę.

`Step4Test` ma dodatkowy test `euCountriesCannotBeModified`, bo niemodyfikowalna lista to świadoma zmiana zachowania wprowadzona dopiero w kroku 4.

## Efekt

Formuła czyta się jak opis cennika: `basePrice - quantityDiscount + shipping`. Zmiana stawki VAT albo limitu dostawy to jedna linia. Każdy próg ma nazwę, którą można wyszukać. Następny ruch: `SHIPPING_CAP` przenieść do konfiguracji, jeśli dział sprzedaży ma go zmieniać bez wydania.

## Pytanie kontrolne

Biblioteka cenowa ma `public static final int BULK_THRESHOLD = 500;`. Zmieniamy wartość na 300 i wydajemy nową wersję biblioteki, ale moduł zamówień nie jest przekompilowany. Jaki próg widzi moduł zamówień i dlaczego przy `BigDecimal` byłoby inaczej?
