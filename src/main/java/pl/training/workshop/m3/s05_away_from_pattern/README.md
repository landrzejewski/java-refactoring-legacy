# m3/s05 – Fabryka, Strategia i dekorator dla jednej metody płatności: refaktoryzacja od wzorca

**Slajdy:** 3.5 (Wzorzec projektowy · Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca · Sygnały nadmiaru wzorca)
**Technika:** Inline Function (fabryka), Remove Middle Man / usunięcie przelotowego dekoratora, Collapse Hierarchy (Fowler); kierunek „away from a pattern” (Kerievsky)
**Kod:** `start/` (`PaymentStrategyFactory`, `PaymentStrategy`, `CardPaymentStrategy`, `LoggingPaymentDecorator`) · kontrakt (nie zmieniaj): `Checkout`, `PaymentGateway`, konstruktor `ShopCheckout(PaymentGateway)`
**Test:** `scripts/warsztat.sh test m3/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Pojęcie wzorca pochodzi od Alexandra. Według GoF wzorzec ma cztery elementy: **nazwę, problem, rozwiązanie i konsekwencje**. Konsekwencje są tak samo ważne jak rozwiązanie. Strategia ułatwia dodawanie wariantów, ale rozprasza logikę i wymaga, żeby ktoś wybierał strategię. Gdy problemu nie ma, zostają same koszty.

Kerievsky opisuje dwa błędy: **nadmierne projektowanie** (elastyczność, której nikt nie potrzebuje) i **niedostateczne projektowanie** (kod splątany przez kolejne dopiski). Wyróżnia też trzy kierunki pracy:

- **do wzorca**: refaktoryzacja kończy się pełną postacią wzorca;
- **w kierunku wzorca**: refaktoryzacja zatrzymuje się, gdy problem zniknął;
- **od wzorca**: usuwa wzorzec, który przestał być potrzebny, np. Strategię z jedną implementacją po wycofaniu drugiej metody płatności.

Sygnały nadmiaru wzorca:

- interfejs od dawna ma jedną implementację i nie służy testom ani DIP;
- fabryka zawiera jedno `new` i nie podejmuje żadnej decyzji;
- konfiguracja jest trudniejsza niż kod;
- dekorator albo pośrednik przekazuje wywołania bez zmian;
- dodanie zwykłej funkcji wymaga zmian w kilku klasach wzorca.

Usuwanie wzorca to refaktoryzacja jak każda inna: **najpierw klienci przestają korzystać z pośrednictwa, potem znikają typy.**

## Sytuacja

```java
this.payment = new LoggingPaymentDecorator(PaymentStrategyFactory.create(gateway));
```

Dwa lata temu sklep wycofał przelew i raty. Zostały po nich:

- fabryka z jednym `new`;
- interfejs `PaymentStrategy` z jedną implementacją;
- dekorator „logujący”, który od przeniesienia logowania do bramki tylko przekazuje wywołanie.

Zmiana komunikatu odmowy wymaga przejścia przez cztery typy, zanim znajdzie się `CardPaymentStrategy`.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s05 0 1` (0 = start).

0. **Sprawdź, czy wzorzec rozwiązuje jakiś problem.** Ile wariantów istnieje dziś (jeden)? Czy fabryka podejmuje decyzję (nie)? Czy dekorator coś zmienia (przeczytaj jego kod, nie nazwę)? Czy któryś interfejs służy testom albo DIP (tak, `PaymentGateway`)?
1. **Klienci wołają konstruktor zamiast fabryki (`step1`).** `new CardPaymentStrategy(gateway)` w kasie. Fabryka bez klientów znika (Inline Function).
   **Dlaczego:** najpierw klienci przestają korzystać z pośrednictwa. Fabryka miała jednego klienta, więc jej usunięcie mieści się w tym samym kroku.
2. **Usunięcie przelotowego dekoratora (`step2`).** Kasa trzyma strategię wprost.
   **Dlaczego:** dekorator nie zmieniał ani argumentów, ani wyniku, ani wyjątków. Testy przed i po dają ten sam wynik.
3. **Collapse Hierarchy (`step3`).** `PaymentStrategy` i `CardPaymentStrategy` zostają scalone w `CardPayment`.
   **Dlaczego:** interfejs z jedną implementacją, bez roli w testach i DIP, to sam koszt. Gdy wróci druga metoda płatności, Extract Interface odtworzy Strategię, wtedy już jako refaktoryzację **do** wzorca, bo pojawi się problem.

## Na co uważać

- **Port `PaymentGateway` zostaje.** To też interfejs z jedną produkcyjną implementacją, ale służy podstawieniu w teście i odwraca zależność od klienta HTTP operatora. Kontrakt testowy bez niego się nie skompiluje, a miara `typesShrinkPortStays` sprawdza, że jest nadal używany.
- **Dekorator, który „nic nie robi”, może jednak coś robić.** Zanim go usuniesz, przeczytaj jego kod. Gdyby przechwytywał wyjątki albo zaokrąglał kwotę, jego usunięcie zmieniłoby zachowanie. Testy `paid` i `declined` sprawdzają kwotę przekazaną do bramki i obsługę odmowy.
- **Obsługa odmowy siedzi w strategii.** Przy scalaniu hierarchii łatwo zgubić `try/catch`. Wtedy odmowa wychodzi z kasy jako wyjątek (test `declined`).
- **Nie usuwaj wszystkiego naraz.** Trzy kroki to trzy przebiegi testów. Jeśli coś pęknie, wiadomo, który typ był potrzebny.

## Testy

- `CheckoutContractTest`:
  - płatność (dokładna kwota w bramce);
  - odmowa (`DECLINED` z powodem);
  - miara: liczba typów w wariancie (5 → 4 → 3 → 2) i to, że port bramki jest nadal wywoływany.

## Efekt

Dwie klasy zamiast pięciu. Komunikat odmowy zmienia się w jednym miejscu, które widać z kasy. Strategię da się wprowadzić z powrotem, gdy pojawi się druga metoda płatności. Ćwiczenie m3/ex05 pokazuje ten kierunek: w stronę wzorca.

## Pytanie kontrolne

Po czym rozpoznać, że wzorzec w kodzie stał się nadmiarem? Dlaczego usuwanie wzorca też robi się małymi krokami, skoro „tylko usuwamy kod”?
