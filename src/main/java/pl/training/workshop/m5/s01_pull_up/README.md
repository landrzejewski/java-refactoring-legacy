# m5/s01 – Trzy płatności z tą samą kwotą i opisem: przeniesienie w górę

**Slajdy:** 5.1 (Przeniesienie metody w górę · Mechanika przeniesienia metody w górę · Przeniesienie pola w górę · Przesłanianie pól i pola statyczne)
**Technika:** Pull Up Method, Pull Up Field, Pull Up Constructor Body (Fowler)
**Kod:** `start/Payment.java`, `start/CardPayment.java`, `start/TransferPayment.java`, `start/BlikPayment.java` · kontrakt (nie zmieniaj): `PaymentView`, `Referenced`; konstruktory `CardPayment(String, BigDecimal, Clock)`, `TransferPayment(String, BigDecimal, Clock)`, `BlikPayment(BigDecimal, Clock)` i statyczne `resetSequence()`
**Test:** `scripts/warsztat.sh test m5/s01` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy kilka podklas ma metody o tym samym działaniu, każda zmiana reguły wymaga zmiany wszystkich kopii. Przeniesienie w górę zostawia jedną wersję w klasie bazowej.

- **Porównuje się zachowanie, nie zapis.** Konkatenacja i `String.format("%s", ...)` dają ten sam tekst; dwie identyczne tekstowo metody mogą czytać pola o różnym znaczeniu.
- Metoda trafia na **najniższy poziom**, który obejmuje wszystkie kopie, i tylko jeśli jest poprawna dla każdej podklasy tego poziomu.
- Mechanika: ujednolić kopie → brakujące pola przenieść w górę albo zadeklarować metody abstrakcyjne → ujednolicić sygnatury → skopiować jedną wersję w górę → usuwać kopie po jednej. Różnica w jednym kroku zostaje w podklasach jako metoda abstrakcyjna (metoda szablonowa, 6.12).
- **Pull Up Field** tylko przy tym samym znaczeniu. Nazwa i typ nie wystarczą: `reference` w karcie to numer transakcji u operatora, w przelewie tytuł przelewu.
- Pole w górze jest `private` i ustawiane przez `super(...)`. Fowler pisze o polu dostępnym dla podklas (`protected`), ale takie pole może zmienić każda przyszła podklasa i cały pakiet (punkt 4.7).
- **Przesłanianie pól:** deklaracja pola, która zostanie w podklasie, przesłania pole bazowe. Metody podklasy czytają jedno, metody bazowe drugie – kompilator milczy.
- **Pole statyczne** przeniesione w górę łączy wartości: zamiast licznika na podklasę jest jeden wspólny.
- **Pull Up Constructor Body:** powtarzane przypisania z konstruktorów podklas trafiają do konstruktora bazowego.

## Sytuacja

`Payment` jest prawie pusta. Każda podklasa ma własne `amount`, `total()`, `describe()` i licznik numeracji, a każdy konstruktor powtarza `this.createdAt = clock.instant()`:

```java
public String describe() { return "karta: " + amount; }                    // CardPayment
public String describe() { return String.format("przelew: %s", amount); }  // TransferPayment
```

Zmiana formatu opisu (np. dodanie waluty) to trzy zmiany i trzy okazje, żeby jedną pominąć. Do tego karta i przelew mają pole `reference` – kuszący kandydat do przeniesienia, choć znaczy co innego.

## Kroki

0. **Przeczytaj `PullUpContractTest`.** Każda płatność jest wołana jako `PaymentView`, czyli przez typ bazowy. `resetSequences()` w `@BeforeEach` czyści statyczne liczniki.
1. **Ujednolicenie `describe()` (`step1`).** Wszystkie trzy mają postać `method() + ": " + amount`, gdzie `method()` to prywatna metoda podklasy.
   **Dlaczego:** krok 1 mechaniki. Testy opisów potwierdzają, że `String.format("%s")` i konkatenacja dawały to samo. Dopiero identyczne kopie można przenieść jedną operacją.
2. **Pull Up Field: `amount` i `total()` (`step2`).** `Payment` ma `private final BigDecimal amount`, konstruktor `Payment(amount)` i `total()`. Podklasy wołają `super(amount)` i tracą WSZYSTKIE swoje deklaracje `amount` oraz `total()`. `describe()` w podklasach czyta `total()`.
   **Dlaczego:** `describe()` korzysta z kwoty, więc kwota musi być w górze przed metodą (krok 2 mechaniki). Pole jest prywatne, bo podklasy potrzebują tylko odczytu.
3. **Pull Up Method: `describe()` (`step3`).** Jedno `describe()` w `Payment`, różnica w abstrakcyjnym `method()`, nadpisanym w podklasach.
   **Dlaczego:** metody różniły się jednym elementem – w górę idzie szkielet, różnica zostaje na dole.
4. **Pull Up Constructor Body (`step4`).** `Payment(amount, clock)` ustawia `createdAt`, pole staje się `private final`.
   **Dlaczego:** usuwa ostatnie powtórzenie z konstruktorów. Liczniki `static sequence` zostają w podklasach (komentarz w kodzie).

`reference` zostaje w `CardPayment` i `TransferPayment` przez wszystkie kroki.

## Na co uważać

- **Zostawione pole podklasy (pułapka ze slajdu).** Naiwny Pull Up Field: `protected BigDecimal amount` w `Payment`, a w `CardPayment` deklaracja została i konstruktor ustawia „swoje” pole. `total()` z klasy bazowej zwraca `null`. Próba w `step2` – padły `totalEqualsAmountForEverySubtype` („expected 120.00 but was null”) i `cardDescription` („karta: null”). Test wołający `CardPayment` przez jego własną klasę i czytający pole podklasy tego nie zobaczy.
- **Licznik statyczny w górze.** Przy przenoszeniu treści konstruktora kusi, żeby `++sequence` też trafiło do `Payment`. Wtedy wszystkie podklasy dzielą jeden licznik. Próba w `step4` – `eachKindHasItsOwnSequence` pada („PRZELEW/3” zamiast „PRZELEW/1”).
- **`reference` w górę.** Ta sama nazwa i typ, inne znaczenie. W `Payment` stałoby się polem bez znaczenia dla BLIK (`null`), a kod zwrotu mógłby wysłać tytuł przelewu do operatora kart. Łapie to `blikHasNoReference`.
- **„Ujednolicenie” przez `%.2f`.** `String.format("%.2f", amount)` zależy od domyślnego `Locale` (w polskim daje przecinek). To zmiana zachowania, a nie ujednolicenie zapisu.

## Testy

- `PullUpContractTest` (abstrakcyjny): opis każdego rodzaju, `total()` i `createdAt` dla każdego podtypu przez typ bazowy, osobna numeracja rodzajów, znaczenie `reference`.
- Wszystkie testy działają w każdym wariancie, a hooki w `StartTest` … `Step4Test` różnią się tylko pakietem.

## Efekt

Zmiana formatu opisu albo sposobu ustalania chwili utworzenia to jedna zmiana w `Payment`. Nowy rodzaj płatności dostarcza tylko `method()`, numerację i własne pola.

## Pytanie kontrolne

Dlaczego dwa pola o tej samej nazwie i typie w różnych podklasach nie zawsze nadają się do przeniesienia w górę i co się dzieje, gdy po przeniesieniu pola jego deklaracja w podklasie zostanie?
